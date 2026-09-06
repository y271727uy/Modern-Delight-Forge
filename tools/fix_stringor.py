from pathlib import Path

needle = ', \\"\\"'
# actual file content is backslash-quote-backslash-quote from python regex
broken = r', \"\"'
# In the java files we saw: , \"\")
broken = ', \\"\\"'

# Represent the two-char sequence \ " \ " as it appears in the Java source
broken_seq = '\\"\\"'

for p in Path('src/main/java').rglob('*.java'):
    t = p.read_text(encoding='utf-8')
    if '\\"\\"' in t or broken_seq in t:
        n = t.replace('\\"\\"', '""')
        p.write_text(n, encoding='utf-8')
        print('fixed', p)
