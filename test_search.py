import tempfile
import subprocess
import unittest
from pathlib import Path
from ask import read_index, search


class SearchTest(unittest.TestCase):
    def test_collect(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp)/'notes.tsv'
            subprocess.run(['java', 'Collect', 'notes', str(path)], check=True)
            records = list(read_index(path))
            self.assertEqual(len(records), 5)
            self.assertEqual(search(records, '恢复数据库之前')[0][:2], ('restore.md', 2))
            self.assertEqual(search(records, '集成测试')[0][:2], ('release.txt', 2))
            self.assertEqual(search(records, 'unlisted'), [])
            self.assertEqual(search([], '发布'), [])
