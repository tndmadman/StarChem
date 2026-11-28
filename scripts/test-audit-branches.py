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


if __name__ == "__main__":
    unittest.main()
