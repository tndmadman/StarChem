#!/usr/bin/env python3
"""Regression tests for remote-ref enumeration using a disposable Git repository."""
import importlib.util
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

spec = importlib.util.spec_from_file_location("audit_branches", Path(__file__).with_name("audit-branches.py"))
audit = importlib.util.module_from_spec(spec)
spec.loader.exec_module(audit)


class RemoteBranchesTest(unittest.TestCase):
    def test_excludes_symbolic_refs_and_preserves_full_branch_names(self):
        previous = Path.cwd()
        with tempfile.TemporaryDirectory() as directory:
            try:
                os.chdir(directory)
                subprocess.run(["git", "init", "-q", "-b", "main"], check=True)
                audit.git("-c", "user.name=Audit Test", "-c", "user.email=audit@example.invalid",
                          "commit", "--allow-empty", "-m", "fixture")
                sha = audit.git("rev-parse", "HEAD")
                for name in ("origin/main", "origin/feature/nested", "other/main"):
                    audit.git("update-ref", f"refs/remotes/{name}", sha)
                audit.git("symbolic-ref", "refs/remotes/origin/HEAD", "refs/remotes/origin/main")
                audit.git("symbolic-ref", "refs/remotes/origin/default", "refs/remotes/origin/main")
                self.assertEqual(dict(audit.remote_branches("origin")), {
                    "origin/main": sha, "origin/feature/nested": sha,
                })
                self.assertEqual(audit.remote_branches("other"), [("other/main", sha)])
            finally:
                os.chdir(previous)

    def test_net_path_evidence_includes_deleted_paths_and_ignores_unrelated_changes(self):
        previous = Path.cwd()
        with tempfile.TemporaryDirectory() as directory:
            try:
                os.chdir(directory)
                audit.git("init", "-q", "-b", "main")
                audit.git("config", "user.name", "Audit Test")
                audit.git("config", "user.email", "audit@example.invalid")
                Path("old.txt").write_text("old")
                audit.git("add", ".")
                audit.git("commit", "-m", "base")
                base = audit.git("rev-parse", "HEAD")
                audit.git("switch", "-c", "historical")
                audit.git("mv", "old.txt", "new.txt")
                audit.git("commit", "-m", "historical rename")
                historical = audit.git("rev-parse", "HEAD")
                audit.git("switch", "main")
                audit.git("mv", "old.txt", "new.txt")
                Path("unrelated.txt").write_text("newer")
                audit.git("add", ".")
                audit.git("commit", "-m", "candidate rename and unrelated work")
                candidate = audit.git("rev-parse", "HEAD")

                def inspect(candidate_sha):
                    return audit.inspect_branch("origin/historical", historical, base,
                                                candidate_sha, audit.git("rev-parse", candidate_sha + "^{tree}"),
                                                "origin/main", "origin/candidate")

                row = inspect(candidate)
                self.assertEqual(row["classification"], "BLOCKED")
                self.assertEqual(row["net_path_evidence"], "ALL_NET_PATHS_MATCH")
                self.assertEqual(row["matched_net_paths"], ["new.txt", "old.txt"])
                self.assertEqual(row["unmatched_net_paths"], [])
                Path("old.txt").write_text("incorrectly retained")
                audit.git("add", ".")
                audit.git("commit", "-m", "reintroduce deleted path")
                row = inspect(audit.git("rev-parse", "HEAD"))
                self.assertEqual(row["net_path_evidence"], "UNMATCHED_NET_PATHS")
                self.assertEqual(row["unmatched_net_paths"], ["old.txt"])
            finally:
                os.chdir(previous)


if __name__ == "__main__":
    unittest.main()
