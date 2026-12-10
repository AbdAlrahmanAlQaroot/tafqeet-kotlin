import sys,re,collections
SC='ألف|مليون|مليار|تريليون|كوادريليون'
rows=[l.rstrip('\n').split('\t') for l in open(sys.argv[1]) if l.startswith(('P','SM','SF'))]
cats=collections.Counter(); other=[]
for r in rows:
    kind,n,fem,ag,mine,t=r[0],r[1],r[2],r[3],r[4][5:],r[5][7:]
    m=mine; 
    dual=False
    if kind!='P' and re.search(r'(ان|ين) (اثنان|اثنين|اثنتان|اثنتين)$',t):
        t=re.sub(r' (اثنان|اثنين|اثنتان|اثنتين)$','',t); dual=True
    t2=re.sub(r'مائتا (?=و)','مائتان ',t) if kind!='P' else t
    if t2!=t: t=t2; dual=True
    if t==m:
        cats['tafqit-quirk: redundant اثنان after dual noun / مائتا before و']+=1; continue
    m2=re.sub(r'(مائة|مائتا|مائتي|مائتان|مائتين) ('+SC+r') و(?=('+SC+'))',r'\1 و',m)
    m2=re.sub(r'(مائة|مائتا|مائتي|مائتان|مائتين) ('+SC+r') و(?=('+SC+'))',r'\1 و',m2)
    m2=m2.replace('مائتا و','مائتان و').replace('مائتي و','مائتين و')
    if t==m2:
        cats['tafqit drops scale word after hundreds (ambiguous 102000 -> "مائة وألفان")']+=1; continue
    other.append((r,t,m2))
for k,v in cats.items(): print(v,k)
print('other',len(other))
for x in other[:30]: print(x)
