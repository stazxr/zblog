// 96px cells. Each row has 12 timed drawings. All offsets are whole pixels.
const breath = [0,0,-1,-1,-2,-2,-2,-1,-1,0,0,0]
const swish = [0,1,2,3,3,2,1,0,-1,-2,-2,-1]
const expressions = {tilt:4,cool:5,error:6,pet:7}
const ink='#563322', gold='#edb477', milk='#ffebca', pink='#ed9985'

function drawCat(canvas,pose,frame){
  const c=canvas.getContext('2d')
  c.clearRect(0,0,96,96)
  if(!portrait.naturalWidth)return
  c.save()
  c.imageSmoothingEnabled=false
  const lift=breath[frame], swing=swish[frame]
  function part(index,x,y,w,h,dx=0,dy=0){
    c.drawImage(portrait,index*96+x,y,w,h,x+dx,y+dy,w,h)
  }
  function rect(x,y,w,h,color){
    c.fillStyle=color
    c.fillRect(x,y,w,h)
  }
  function stamp(x,y,rows){
    const colors={x:ink,g:gold,w:milk,p:pink,r:'#d95e51',s:'#bc804e',b:'#34746b'}
    rows.forEach((row,j)=>[...row].forEach((pixel,i)=>{
      if(colors[pixel])rect(x+i,y+j,1,1,colors[pixel])
    }))
  }
  // Integer spans keep the outline crisp even at the joints.
  function oval(x,y,w,h,color){
    for(let i=-h;i<=h;i++){
      const r=Math.round(w*Math.sqrt(1-(i/(h+.3))**2))
      rect(x-r,y+i,2*r+1,1,color)
    }
  }
  function meow(bob){
    const opening=[0,1,2,3,3,2,1,0,0,0,0,0][frame]
    if(!opening)return
    const mouths=[
      [],
      ['.xxxxx.','..xpx..','...x...'],
      ['.xxxxx.','.xxxxx.','.xpppx.','..xxx..'],
      ['.xxxxx.','xxxxxxx','xxxxxxx','xxpppxx','.xpppx.','..xxx..']
    ]
    stamp(55,38+bob,mouths[opening])
    if(opening>=2){
      const x=86+opening
      stamp(x,28+bob,['...gg','..gg.','.gg..','.....','...gg','..ggg'])
    }
  }
  function butterfly(){
    // Leave the original sitting silhouette intact throughout the loop.
    part(9,0,0,96,96)
    const x=[8,9,11,13,14,14,13,11,9,7,6,6][frame]
    const y=[24,22,20,19,18,19,21,23,25,27,27,26][frame]
    const wings=[
      ['.bb.....bb.','bwwb...bwwb','bwwwbxbwwwb','.bbwbxbwbb.','..bbbxbbb..','.bwwbxbwwb.','..bb...bb..'],
      ['..bb...bb..','..bwb.bwb..','..bwbxbwb..','...bbxbb...','...bwxwb...','...bbxbb...'],
      ['....b.b....','....b.b....','....bxb....','....bxb....','....bxb....','.....x.....']
    ]
    stamp(x-5,y-3,wings[[0,1,2,1][frame%4]])
  }
  function sparkle(x,y){
    stamp(x,y,['..s..','..g..','sgwgs','..g..','..s..'])
  }
  if(pose==='sleep'||pose==='night'){
    // Hold chin, paws and tail still. Only the back moves with breathing.
    part(3,0,37,96,59)
    if(lift<0){
      c.clearRect(46,37,42,19)
      part(3,46,37,42,19,0,-1)
      part(3,46,55,42,1)
    }
    if(pose==='night'){
      stamp(59,10+lift,[
        '.....xxxxxx...','...xxwwwx.....','..xwwwgx......',
        '.xwwwgx.......','.xwwggx.......','xwwwggx.......',
        'xwwwgggx......','xwwwggggx....x','xwwwgggggxxxxw',
        '.xwwwgggggggwx','.xwwwwgggggwx.','..xxwwwwwwxx..','....xxxxxx....'])
      sparkle(39,20+swing)
      sparkle(78,27-swing)
      if(frame<6)sparkle(19,34)
    }else{
      for(let i=0;i<3;i++){
        const age=(frame+12-i*3)%12
        if(age<8)stamp(44+i*10,24-i*6-Math.floor(age/2),['xxxxx','...x.','..x..','.x...','xxxxx'])
      }
    }
  }else if(pose==='type'||pose==='read'){
    const typing=pose==='type',index=typing?1:2
    part(index,0,0,96,96)
    if(typing){
      // Anchor the shoulder. The full mitten travels one pixel per tick.
      const liftPaw=[0,1,2,2,1,0,0,1,2,1,0,0][frame]
      rect(35,79,14,3,'#684836')
      rect(36,81,12,1,'#c3a99a')
      const y=77-liftPaw
      oval(41,y,8,4,ink)
      oval(41,y,7,3,milk)
      oval(36,75,5,4,gold)
      oval(36,76,4,2,'#ffd296')
      rect(43,y+2,1,2,'#cd956b')
      rect(46,y+1,1,2,'#cd956b')
      if(frame%4<2)sparkle(75,38)
    }else{
      sparkle(13,32+swing)
      if(frame<6)sparkle(22,23)
    }
  }else if(pose==='butterfly'){
    butterfly()
  }else if(pose==='dress'){
    part(8,0,0,96,54,0,lift)
    part(8,0,52,96,44)
    sparkle(16,36+swing)
    sparkle(79,22-swing)
  }else{
    const drag=pose==='drag'
    if(drag)c.translate(0,-5+lift)
    const variant=expressions[pose]
    const jump=pose==='pet'?[0,-2,-4,-3,-1,0,0,0,0,0,0,0][frame]:0
    const bob=Math.max(-2,lift+jump)
    // Forelegs and bib stay in place while head and pendant move.
    part(0,0,51,96,45)
    part(0,26,45,62,17,0,Math.round(bob/2))
    if(variant){
      part(variant,0,0,96,65,0,bob)
      if(pose==='pet')c.clearRect(85,0,11,30)
      if(pose==='cool')c.clearRect(84,35,10,12)
    }else{
      part(0,0,0,96,52,0,bob)
      if(frame===9){
        for(const x of [44,62]){
          stamp(x,27,['ggggggggggg','ggggggggggg','ggggggggggg','xgggggggggx','gxxgggggxxg','ggxxxxxxxgg','wwwwwwwwwww'])
        }
      }
    }
    if(pose==='hello')meow(bob)
    if(drag){
      // Extend the existing pair of paws instead of adding another foot.
      for(const x of [49,60]){
        const dy=3+(x===49?swing:-swing)
        for(let j=0;j<dy;j++)part(0,x,80,11,1,0,j)
        part(0,x,80,11,9,0,dy)
      }
    }
    if(pose==='pet')stamp(14,25+swing,['.rr..rr.','rrrrrrrr','rrrwrrrr','.rrrrrr.','..rrrr..','...rr...'])
    if(pose==='cool')stamp(10,40+swing,['..xxx..','.xwwwx.','xwwwwwxx','.xwwwx.','..xxx..'])
  }
  c.restore()
}
