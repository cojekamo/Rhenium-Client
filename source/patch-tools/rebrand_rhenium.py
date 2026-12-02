import zipfile,re,struct,json,collections, pathlib
src=pathlib.Path('/mnt/data/Rhenium-Client-1.0.2.jar')
out=pathlib.Path('/mnt/data/Rhenium-Client-1.0.2-Rebranded.jar')
pat=re.compile(b'donut',re.I)
def rename(b):
 return pat.sub(lambda m: b'RHENIUM' if m[0].isupper() else b'Rhenium' if m[0][:1].isupper() else b'rhenium',b)
def pathrename(n):return rename(n.encode()).decode()
changes=collections.Counter(); exceptions=[]
def parse_class(b, transform=False):
 assert b[:4]==b'\xca\xfe\xba\xbe'
 count=int.from_bytes(b[8:10],'big');p=10;i=1;pieces=[b[:10]]; values=[]
 while i<count:
  start=p;t=b[p];p+=1
  if t==1:
   ln=int.from_bytes(b[p:p+2],'big');p+=2;v=b[p:p+ln];p+=ln;values.append((i,v))
   if transform:
    w=v if v==b'DonutFolia' else rename(v)
    if w!=v:changes['class_utf8_constants']+=1
    pieces.append(b'\x01'+struct.pack('>H',len(w))+w)
  elif t in (3,4,9,10,11,12,17,18):p+=4
  elif t in (5,6):p+=8;i+=1
  elif t in (7,8,16,19,20):p+=2
  elif t==15:p+=3
  else:raise ValueError((t,i,p))
  if t!=1 and transform:pieces.append(b[start:p])
  i+=1
 return (b''.join(pieces)+b[p:] if transform else b),values,b[p:]
def manifest(b):
 # Unfold continuation lines before renaming: identifiers can be split across lines.
 b=b.replace(b'\r\n',b'\n').replace(b'\n ',b'')
 lines=b.split(b'\n'); out=[]
 for l in lines:
  l=rename(l)
  out.append(l[:70]);l=l[70:]
  while l:out.append(b' '+l[:69]);l=l[69:]
 return b'\r\n'.join(out)
with zipfile.ZipFile(src) as a, zipfile.ZipFile(out,'w',compression=zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 names=set()
 for info in a.infolist():
  n=info.filename;b=a.read(info);new=pathrename(n)
  if new!=n:changes['renamed_paths']+=1
  if n.endswith('.class'):
   w,_,tail=parse_class(b,True)
   _,_,newtail=parse_class(w)
   assert tail==newtail
   changes['classes_checked']+=1
  elif n=='META-INF/MANIFEST.MF':w=manifest(b)
  elif n=='fabric.mod.json':
   obj=json.loads(b);authors=obj['authors'];obj=json.loads(rename(b));obj['authors']=authors;w=(json.dumps(obj,indent=2,ensure_ascii=False)+'\n').encode()
  elif n.startswith('licenses/') or n.startswith('LICENSE_'):
   w=b # original legal notices preserved byte-for-byte
  elif pat.search(b):
   # All remaining hits were checked to be text JSON resource files.
   assert n.endswith('.json'),n
   w=rename(b);json.loads(w)
  else:w=b
  if w!=b:changes['modified_entries']+=1
  assert new not in names,new;names.add(new)
  ni=zipfile.ZipInfo(new,info.date_time);ni.external_attr=info.external_attr;ni.create_system=info.create_system;ni.compress_type=zipfile.ZIP_DEFLATED
  z.writestr(ni,w)
with zipfile.ZipFile(out) as z, zipfile.ZipFile(src) as a:
 assert z.testzip() is None
 assert len(z.namelist())==len(a.namelist())
 assert not any('donut' in n.lower() for n in z.namelist())
 meta=json.loads(z.read('fabric.mod.json'));assert meta['id']=='rhenium';assert meta['version']=='1.0.2'
 for e in meta['entrypoints']['client']:assert e.replace('.','/')+'.class' in z.namelist()
 for m in meta['mixins']:
  mix=json.loads(z.read(m));assert all(mix['package'].replace('.','/')+'/'+c+'.class' in z.namelist() for c in mix['client'])
 assert meta['icon'] in z.namelist()
 mf=z.read('META-INF/MANIFEST.MF').replace(b'\r\n ',b'')
 assert not pat.search(mf)
 m=re.search(rb'Fabric-Loom-Client-Only-Entries: ([^\r\n]+)',mf)
 assert all(e.decode() in z.namelist() for e in m[1].split(b';') if e), 'manifest reference missing'
 for n in z.namelist():
  b=z.read(n)
  if pat.search(b):
   if n.endswith('.class'):
    _,vs,_=parse_class(b)
    assert all(v==b'DonutFolia' for _,v in vs if pat.search(v)),n
    assert n.endswith('/ChunkFinderScanner.class')
   else:assert n=='fabric.mod.json' or n.startswith('LICENSE_') or n.startswith('licenses/'),n
   exceptions.append(n)
 print('Counts',dict(changes));print('Remaining legal/server references:',*exceptions,sep='\n');print('metadata',meta);print('size',out.stat().st_size)
