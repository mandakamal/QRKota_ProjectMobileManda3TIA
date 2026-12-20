"""Multinomial Naive Bayes, add-one smoothing, equal class priors."""
from pathlib import Path
from collections import Counter
import math,re
root=Path(__file__).resolve().parent
rows=[line.split('\t') for line in (root/'dataset.tsv').read_text(encoding='utf8').splitlines()]
tokens=lambda s:re.findall('[a-z]+',s.lower())
counts={label:Counter(tokens(train)) for label,train,test in rows}
vocab=sorted(set().union(*counts.values()))
weights={w:[math.log((c[w]+1)/(sum(c.values())+len(vocab))) for c in counts.values()] for w in vocab}
def write(path,lines):
    path.parent.mkdir(exist_ok=True,parents=True)
    path.write_text('\n'.join('\t'.join(map(str,line)) for line in lines)+'\n',encoding='utf8')
write(root.parent/'app/src/main/assets/intent.tsv',[list(counts)]+[[w]+v for w,v in weights.items()])
results=[]
for label,train,test in rows:
    for sentence in test.split('|'):
        x=[weights[w] for w in tokens(sentence) if w in weights]
        scores=list(map(sum,zip(*x)))
        predicted=list(counts)[scores.index(max(scores))]
        results.append([sentence,label,predicted])
write(root/'evaluasi.tsv',results)
print(sum(a==b for _,a,b in results),'/',len(results))
