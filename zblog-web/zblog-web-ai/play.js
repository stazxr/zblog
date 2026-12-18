const $=id=>document.getElementById(id)
const cat=$('cat'),scene=$('scene'),land=$('land')
let dark=false
function landscape(){
  const w=land.width=Math.round(scene.clientWidth/3),h=land.height=Math.round(scene.clientHeight/3)
  const c=land.getContext('2d')
  const box=(x,y,a,b,col)=>{c.fillStyle=col;c.fillRect(Math.floor(x),Math.floor(y),a,b)}
  box(0,0,w,h,dark?'#333959':'#a9dee1')
  for(let i=0;i<40;i++)box(i*71%w,i*37%65,1,1,dark?'#fff3bf':'#dcf0e8')
  for(let i=-10;i<=10;i++){
    const r=Math.round(Math.sqrt(100-i*i))
    box(w*.79-r,30+i,2*r,1,dark?'#ffeed2':'#ffe492')
  }
  for(const [x,y] of [[.04,26],[.66,44],[.3,56],[.9,17]]){
    for(let i=0;i<5;i++)box(w*x+i*6,y-i%3*2,14,5+i%3*2,dark?'#636785':'#fff9e8')
  }
  for(let x=0;x<w;x+=2){
    const hill=h*.57+Math.sin(x/24)*9+Math.sin(x/11)*4
    box(x,hill,2,h,dark?'#455373':'#83bba7')
    box(x,h*.63+Math.cos(x/19)*8,2,h,dark?'#364c60':'#5c9d83')
  }
  box(0,h*.78,w,h,dark?'#496153':'#b4ca73')
  for(let i=0;i<120;i++)box(i*43%w,h*.78+i*13%(h*.22),3,1,dark?'#618074':'#d5de88')
  for(const x of [5,w-16]){
    box(x,15,11,h*.7,'#67422f')
    box(x+2,16,4,h*.68,'#925f3e')
    for(let i=0;i<55;i++){
      const dx=(i*17%45)-22, y=i*23%49
      box(x+dx,y-8,16,14,dark?['#263c46','#36514c','#496153'][i%3]:['#458661','#72a751','#a5c958'][i%3])
    }
  }
  for(let i=0;i<24;i++){
    const x=i*37%w,y=h*.84+i*13%(h*.15)
    box(x,y,1,4,'#48805a')
    box(x-2,y-1,5,2,i%2?'#fff1c2':'#f59978')
    box(x,y-2,1,4,'#ffcf63')
  }
}
new ResizeObserver(landscape).observe(scene)
$('theme').onclick=()=>{
  dark=!dark
  $('theme').textContent=dark?'切换日景':'切换夜景'
  landscape()
  choose(dark?'night':'idle')
}
const poses={
 idle:['待机','我在听，尾巴也在听。'],hello:['打招呼','喵～你好呀，我是小隅！'],butterfly:['看蝴蝶','嘘，别把它吓跑啦。'],
 tilt:['歪头','嗯？你刚才说猫条了吗？'],pet:['摸头','呼噜噜……再摸一下。'],cool:['高冷','手可以拿开了，人类。'],
 type:['敲键盘','今天的代码由我接管。'],read:['陪读','这本书刚好够我趴。'],sleep:['睡觉','呼……喵……'],
 drag:['拎起','诶？我的脚怎么离地了！'],night:['晚安','明天再改这个 Bug 吧。'],error:['惊讶','谁动了我的键盘？'],dress:['小裙子','今天是小隅公主当班。']
}
let pose,frame=0,last=Date.now(),pointer,clicks=0,lastPet=0
const buttons={}
function choose(name){
  pose=name
  frame=0
  last=Date.now()
  $('state').textContent='● 小隅 · '+poses[name][0]
  $('say').textContent=poses[name][1]
  for(const key in buttons)buttons[key].setAttribute('aria-pressed',key===name)
  drawCat(cat,pose,frame)
}
for(const [key,[label]] of Object.entries(poses)){
  const button=document.createElement('button')
  button.textContent=label
  button.onclick=()=>choose(key)
  $('actions').append(button)
  buttons[key]=button
}
function pet(){
  clicks=Date.now()-lastPet<900?clicks+1:1
  lastPet=Date.now()
  choose(clicks>=3?'cool':'pet')
}
function position(x,y){
  const half=cat.clientWidth/2
  cat.style.left=Math.max(half,Math.min(scene.clientWidth-half,x))+'px'
  cat.style.top=Math.max(half,Math.min(scene.clientHeight-half,y))+'px'
}
cat.onpointerdown=e=>{
  if(!e.isPrimary||e.button!==0)return
  cat.setPointerCapture(e.pointerId)
  pointer={x:e.clientX,y:e.clientY,left:cat.offsetLeft,top:cat.offsetTop}
}
cat.onpointermove=e=>{
  if(!pointer||!e.isPrimary)return
  const dx=e.clientX-pointer.x,dy=e.clientY-pointer.y
  if(!pointer.moved&&Math.hypot(dx,dy)<5)return
  if(!pointer.moved)choose('drag')
  pointer.moved=true
  position(pointer.left+dx,pointer.top+dy)
}
cat.onpointerup=e=>{
  if(!pointer||!e.isPrimary)return
  if(pointer.moved)choose('tilt')
  else pet()
  pointer=null
}
cat.onpointercancel=()=>{pointer=null;choose('idle')}
cat.onkeydown=e=>{
  if(['Enter',' '].includes(e.key)){e.preventDefault();pet()}
}
window.onresize=()=>position(scene.clientWidth/2,scene.clientHeight*.64)
portrait.decode().then(()=>choose('hello'))

setInterval(()=>{
  if(document.hidden)return
  const elapsed=Date.now()-last
  if(!pointer&&elapsed>45000&&pose!=='sleep')choose('sleep')
  if(!pointer&&elapsed>3000&&['hello','pet','cool','tilt','drag','error'].includes(pose))choose('idle')
  if(matchMedia('(prefers-reduced-motion: reduce)').matches)return
  cat.style.transform='translate(-50%,-50%)'
  frame=(frame+1)%12
  drawCat(cat,pose,frame)
},160)
$('download').onclick=()=>{
  const sheet=document.createElement('canvas'),tile=document.createElement('canvas')
  tile.width=tile.height=96
  sheet.width=12*96
  sheet.height=Object.keys(poses).length*96
  Object.keys(poses).forEach((key,row)=>{
    for(let i=0;i<12;i++){
      drawCat(tile,key,i)
      sheet.getContext('2d').drawImage(tile,i*96,row*96)
    }
  })
  const link=document.createElement('a')
  link.href=sheet.toDataURL()
  link.download='xiaoyu-96.png'
  link.click()
}
