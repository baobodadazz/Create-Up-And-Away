// Run from project root with Node 18+. Exact pixel maps and cuboids for 1.21.1.
import {writeFileSync,mkdirSync} from 'node:fs'
import {deflateSync} from 'node:zlib'
const id='create_up_and_away:', root='src/main/resources/assets/create_up_and_away/'
const json=(path,obj)=>writeFileSync(root+path+'.json',JSON.stringify(obj,null,2)+'\n')
const uint=n=>{let b=Buffer.alloc(4);b.writeUInt32BE(n>>>0);return b}
function chunk(type,data){
 const b=Buffer.concat([Buffer.from(type),data])
 let c=-1
 for(let v of b){c^=v;for(let i=0;i<8;i++) c=c&1?(c>>>1)^0xedb88320:c>>>1}
 return Buffer.concat([uint(data.length),b,uint(~c)])
}
function canvas(w,h){
 const px=Buffer.alloc((w*4+1)*h)
 function dot(x,y,col){px.writeUInt32BE(parseInt(col+'ff',16),y*(4*w+1)+1+4*x)}
 function save(path){
 const dest=root+'textures/'+path+'.png'
 mkdirSync(dest.slice(0,dest.lastIndexOf('/')),{recursive:true})
 writeFileSync(dest,Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
 chunk('IHDR',Buffer.concat([uint(w),uint(h),Buffer.from([8,6,0,0,0])])),
 chunk('IDAT',deflateSync(px)),chunk('IEND',Buffer.alloc(0))]))
 }
 return {save,dot}
}
const colors={
 brass:'593522 895328 b77b35 d69c49 efc76b ffe69c',
 copper:'592d28 873d29 ae532d d8723b f49c5d ffc388',
 steel:'252632 414250 626371 858794 aeb1b9 d7d6ce',
 leather:'311f20 482c25 653c2a 844932 a8613d cc8750',
 cloth:'0e2229 163338 1b474a 26575a 367073 528989',
 lens:'112f3a 11616a 168591 25babb 73e7d3 d6fff4',
 off:'291e25 442128 61262a 853231 ae4c37 d86945',
 on:'732122 a42024 d53224 ff5033 ff9153 ffd493'
}
for(let k in colors){
 const p=colors[k]=colors[k].split(' '), c=canvas(16,16)
 for(let y=0;y<16;y++)for(let x=0;x<16;x++){
 const r=(x*37+y*17+x*y*3)%23
 let n=y===15||x===15?0:y===0?5:x===0?4:y===14?1:x===14?2:
 k==='cloth'||k==='leather'?2+(r<5?1:r===10?-1:0):
 (x===3||x===4||y===2?4:x>10?2:3)+(r<3?-1:r===8?1:0)
 c.dot(x,y,p[n])
 }
 c.save('block/'+k)
}
function skin(boots){
 let c=canvas(64,32)
 function fill(x,y,w,h,k,i){for(let v=0;v<h;v++)for(let u=0;u<w;u++)c.dot(x+u,y+v,colors[k][i])}
 if(boots){
 fill(0,26,16,6,'leather',2);fill(0,30,16,2,'steel',1);fill(0,26,16,1,'brass',4)
 fill(4,28,4,2,'steel',3);fill(5,27,2,1,'brass',2);fill(8,16,4,4,'steel',1)
 }else{
 fill(16,20,24,12,'cloth',2);fill(20,16,16,4,'cloth',1)
 fill(40,20,16,5,'cloth',2);fill(44,16,8,4,'brass',4)
 fill(40,20,16,3,'brass',3);fill(40,20,16,1,'brass',5);fill(40,23,16,1,'leather',1)
 for(let x of [21,26,33,38]){
 fill(x,20,1,12,'leather',3);fill(x,22,1,1,'brass',5)
 }
 for(let x of [33,36]){
 fill(x,21,3,8,'copper',1);fill(x+1,22,1,6,'copper',4)
 for(let y of [22,27]) fill(x,y,3,1,'brass',4)
 }
 fill(16,29,24,2,'leather',1);fill(22,29,4,2,'brass',3);fill(23,29,2,1,'brass',5)
 fill(22,20,4,1,'cloth',0);fill(23,21,2,1,'cloth',0)
 fill(22,23,4,4,'brass',3);fill(23,24,2,2,'lens',3);fill(23,24,1,1,'lens',5)
 }
 const name=boots?'hook':'flight_suit'
 c.save('models/armor/'+name+'_layer_1')
 c.save('entity/equipment/humanoid/'+name)
}
skin(false);skin(true)
const textures={particle:id+'block/brass'}
for(let k in colors)textures[k]=id+'block/'+k
let parts=[]
function box(k,x,y,z,X,Y,Z){
 const faces={}
 for(let side of ['up','down','north','south','west','east'])
   faces[side]={texture:'#'+k,uv:[0,0,16,16]}
 parts.push({from:[x,y,z],to:[X,Y,Z],faces})
}
function pose(rotation,translation,s){return {rotation,translation,scale:[s,s,s]}}
const display={gui:pose([24,210,0],[0,0,0],.86),ground:pose([0,0,0],[0,3,0],.48),
 fixed:pose([0,180,0],[0,0,0],.85)}
for(let hand of ['left','right']){
 display['firstperson_'+hand+'hand']=pose([0,210,0],[1,2,0],.52)
 display['thirdperson_'+hand+'hand']=pose([65,180,0],[0,3,1],.46)
}
function save(name,item=false){
 json('models/'+(item?'item/':'block/')+name,{textures,elements:parts,...(item?{display,gui_light:'side'}:{})})
}
function port(){
 box('steel',4.5,11,4.5,11.5,12,11.5)
 box('brass',5,12,5,11,13,11)
}
const shaft=()=>box('steel',6,12.99,6,10,16,10)
for(let motor of [false,true]){
 const name=motor?'spring_motor':'torsion_spring'
 parts=[]
 if(motor){
 box('steel',1,0,1,15,1,15);box('leather',1.5,1,1.5,14.5,3,14.5)
 box('brass',1,3,1,15,4,15);box('brass',2,10,2,14,11,14)
 for(let x of [2,12])for(let z of [2,12]){
 box('brass',x,1,z,x+2,3,z+2);box('steel',x,4,z,x+2,10,z+2)
 box('brass',x+.2,4.5,z-.15,x+1.8,9.5,z+2.15)
 box('steel',x+.25,11,z+.25,x+1.75,11.6,z+1.75)
 }
 }else{
 box('steel',3,0,3,13,1,13);box('brass',3.5,1,3.5,12.5,2,12.5)
 box('brass',3,10.5,3,13,11.5,13)
 }
 // Continuous square helix. Successive sides rise a quarter turn.
 let start=motor?4:2, turns=motor?3:4
 for(let i=0;i<turns;i++){
 let y=start+2*i
 box('copper',4,y,4,12,y+1.05,5.5)
 box('copper',10.5,y+.5,5.5,12,y+1.55,12)
 box('copper',4,y+1,10.5,10.5,y+2.05,12)
 box('copper',4,y+1.5,5.5,5.5,y+2.55,10.5)
 }
 port()
 const z=motor?1.5:3.5
 box('brass',6,.45,z-.6,10,2.8,z);box('off',7,.9,z-1,9,2.3,z-.6)
 save(name)
 json('models/block/'+name+'_on',{parent:id+'block/'+name,textures:{off:id+'block/on'}})
 json('blockstates/'+name,{variants:{'powered=false':{model:id+'block/'+name},'powered=true':{model:id+'block/'+name+'_on'}}})
 box('steel',6,1,6,10,16,10);save(name,true)
}
parts=[]
box('cloth',3.5,1,5,12.5,12.5,10)
box('cloth',4.5,12.5,5.5,11.5,14,10)
box('steel',5.5,14,6.5,10.5,14.15,9)
box('leather',3,2,4.5,13,4,10.5)
box('brass',6.5,2,4,9.5,4,4.5)
box('leather',7.25,2.5,3.75,8.75,3.5,4)
for(let x of [1,12]){
 box('cloth',x,7,5,x+3,11,10)
 box('brass',x-.25,9,4.5,x+3.25,12.5,10.5)
 box('brass',x+.25,12.5,5,x+3,13.25,10)
 box('leather',x,8,4.8,x+3,9,10.2)
}
for(let x of [4,10.5]){
 box('leather',x,4,4.25,x+1.5,12.55,5)
 box('brass',x-.15,10,4,x+1.65,11,4.25)
 box('brass',x,5,4,x+1.5,6,4.25)
}
for(let x of [3.5,9]){
 box('copper',x,2,10.5,x+3.5,12,14)
 box('steel',x+.5,1,11,x+3,13,13.5)
 for(let y of [3,9.5])box('brass',x-.2,y,10,x+3.7,y+1.25,14.2)
}
box('brass',5.5,6,3.5,10.5,10,5);box('brass',6,5.5,3.55,10,10.5,4.95)
box('steel',6,6.25,3,10,9.75,3.5);box('lens',6.5,6.5,2.75,9.5,9.5,3)
box('lens',7,7,2.5,8.5,8,2.75);box('brass',8,8,2.45,9,9,2.75)
save('flight_suit',true)
parts=[];port();save('placed_flight_suit')
box('steel',1,0,3,15,1,13);box('brass',1.5,1,3.5,14.5,2,12.5)
for(let x of [1.5,13]){
 box('steel',x,2,9,x+1.5,11.5,11)
 box('brass',x-.15,3,8.8,x+1.65,4,11.2)
 box('brass',x-.15,9,8.8,x+1.65,10,11.2)
}
box('brass',1.5,11,9,14.5,12,11)
box('steel',6,1,3,10,2.25,3.5);box('lens',7,1.25,2.75,9,2,3)
save('flight_dock');shaft();save('flight_dock',true)
for(let name of ['flight_dock','placed_flight_suit']){
 let variants={'mounted=true':{model:id+'block/empty'}}
 for(let [i,d] of ['north','east','south','west'].entries())
 variants['facing='+d+',mounted=false']={model:id+'block/'+name,y:i*90}
 json('blockstates/'+name,{variants})
}
// Hand-pixelled 16 x 16 sprites. Capital letters mark specular edges.
const ink={x:'211f29',s:'484659',S:'9694a0',h:'d6d2c7',b:'86502c',g:'d59640',G:'ffe099',c:'b75634',C:'f18d50',l:'194653',t:'209eaa',T:'55e4d2',w:'e0fff4',a:'653a2c'}
function icon(name,rows){
 let c=canvas(16,16)
 rows.forEach((row,y)=>[...row].forEach((p,x)=>{if(p!=='.')c.dot(x,y,ink[p])}))
 c.save('item/'+name)
}
const core=[
'......xxxx......','.....xGggbx.....','...xxxsSSxxx....','..xGGgggggGgx...',
'.xGgbxllllxbgx..','.xgbxlTwwTtlbx..','xGbxltwwTTttlxgx','xgsxlTtTTtttlxgx',
'xbsxlTttttlllxgx','xgbxllttlttllxbx','.xgbxllllllxbx..','.xGggxxxxxxggx..',
'..xxbgggggbxx...','.....xSSsx......','.....xggbx......','......xxx.......']
icon('levitation_core',core)
icon('incomplete_core',core.map((r,y)=>[...r].map((p,x)=>'wtT'.includes(p)?(x+y<15?'S':'s'):p==='l'?'x':p==='g'?'c':p==='G'?'C':p).join('')))
icon('netherite_dust',[
'................','................','.......x........','....x.....xx....',
'.......xx.......','......xSsx......','....xxhSssx..x..','..xxsSSsxsSx....',
'..xSSxssSssxxx..','.xhSssxhSxxsSsx.','xSSxssSsssxsxsx.','xsssxssxssSssx..',
'.xxxsssssxxxx...','....xxxxx.......','................','................'])
icon('hook_boots',[
'................','..xxxxx..xxxxx..','.xGgggbxxGgggbx.','.xbaaaaxxbaaaax.',
'.xagGgbxxagGgbx.','.xbabba.xbabba..','.xssSsx.xssSsx..','xSSsssx.xSSsssx.',
'xGgggxx.xGggggx.','xssSSsx.xssSSsx.','xShSSsx.xShSSsx.','xxxxxsx.xxxxxsx.',
'..x.Ssx...x.Ssx.','..xSSx....xSSx..','...xx......xx...','................'])
