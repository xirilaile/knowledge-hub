# Knowledge Hub

带段落出处的本地知识库 · JDK 8+ 和 Python 3.10+

Java 遍历 UTF-8 的 Markdown 和 TXT 文档，按空行切分段落。Python 提取中文单字、双字和英文词，用 BM25 排序，最多返回 3 段。若已运行本地 Ollama，可用 `--model 模型名` 让模型根据检索结果生成回答。

## 运行示例

在项目根目录打开 PowerShell，依次执行以下命令。

```powershell
javac -encoding UTF-8 Collect.java
java Collect notes handbook.tsv
python ask.py handbook.tsv "恢复数据库之前"
```

应看到 `files=2 paragraphs=5`，第一条结果引用 `restore.md §2`，并说明先验证备份的校验值。

## 验证

先按上方示例编译 Java 文件。在项目根目录执行以下测试。

```powershell
python -m unittest -v
```

## 使用范围

默认检索离线运行。索引含可还原的正文，请勿公开。仅处理可信目录，单文件最大 4 MiB。重建时需指定新 .tsv 文件名。可选摘要会把问题和命中段落发到本机 11434 端口，引用需要人工核实。
