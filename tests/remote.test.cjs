const vm = require('node:vm');
const fs = require('node:fs');
const assert = require('node:assert/strict');
const path = require('node:path');
const code = fs.readFileSync(path.join(__dirname, '../app/src/main/assets/remote.js'), 'utf8');
let wheel = false, idle = true, legal = true, guide = false, events = [];
const nodes = {
 wheel: {classList:{contains: () => wheel}}, now: {classList:{contains: () => idle}}, 'now-station':{textContent:''},
 legal:{get hidden(){return !legal}}, guide:{get hidden(){return !guide}}, 'legal-ok':{click(){legal=false}}, 'guide-link':{click(){guide=true}}, hint:{textContent:''}
};
const window = {dispatchEvent(e){ if(e.type !== 'keydown') return; events.push(e.key); if(e.key==='q')wheel=!wheel; if(e.key==='Enter'||e.key==='Escape')wheel=false; if(e.key==='Escape')guide=false; if(e.key===' ')idle=false; }};
const document = {getElementById:id=>nodes[id],createElement:()=>({}),head:{appendChild(){}}};
vm.runInNewContext(code,{window,document,KeyboardEvent:class {constructor(type,args){this.type=type;Object.assign(this,args)}}});
const run = window.shieldRadioRemote;
assert.equal(run('back'),false); assert.equal(legal,true); run('select'); assert.equal(legal,false); assert.deepEqual(events,[]);
run('select'); assert.equal(idle,false); assert.deepEqual(events,[' ']);
run('select'); assert.equal(wheel,true); run('right'); run('up'); run('select'); assert.equal(wheel,false);
assert.deepEqual(events.slice(1),['q','ArrowRight','ArrowUp','Enter']);
run('left'); assert.equal(wheel,true); assert.deepEqual(events.slice(-2),['q','ArrowLeft']); run('back'); assert.equal(wheel,false);
run('up'); run('down'); run('mute'); assert.deepEqual(events.slice(-3),['[',']','m']);
run('guide'); assert.equal(guide,true); run('back'); assert.equal(guide,false); assert.equal(run('back'),false);
console.log('Remote mapping mock tests passed. No live site or Android runtime tested.');
