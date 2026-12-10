import fs from 'node:fs/promises';
import path from 'node:path';
import { Presentation, PresentationFile } from '@oai/artifact-tool';

const DIR = '/Users/aakash/AndroidStudioProjects/CattleInsurance/.presentation-build';
const OUT = '/Users/aakash/AndroidStudioProjects/CattleInsurance/output/UNIC_Demo_Flow_Chart.pptx';
const W=1280,H=720, navy='#063765', blue='#0788CC', orange='#CE6038', cream='#FBF6ED', ink='#2B211F', muted='#796E69', paleBlue='#EAF6FC', paleOrange='#FFF0E9', paleGreen='#EAF6EC', green='#287A39', palePurple='#F3EDFA', purple='#6C4C9D';
async function save(b,f){await fs.writeFile(f,new Uint8Array(await b.arrayBuffer()));}
function box(s,x,y,w,h,fill,line='none',round=false){return s.shapes.add({geometry:round?'roundRect':'rect',position:{left:x,top:y,width:w,height:h},fill,line:{style:'solid',fill:line,width:line==='none'?0:1}});}
function t(s,v,x,y,w,h,sz=16,c=ink,b=false,a='left'){const z=s.shapes.add({geometry:'textbox',position:{left:x,top:y,width:w,height:h},fill:'none',line:{style:'solid',fill:'none',width:0}});z.text=v;z.text.style={fontFamily:'Arial',fontSize:`${sz}pt`,color:c,bold:b,textAlign:a,verticalAlign:'middle',margin:0};return z;}
function ln(s,x1,y1,x2,y2,c,w=2){s.shapes.add({geometry:'line',position:{left:x1,top:y1,width:x2-x1,height:y2-y1},fill:'none',line:{style:'solid',fill:c,width:w}});}
function chip(s,v,x,y,w,fill,c){box(s,x,y,w,26,fill,'none',true);t(s,v,x,y+2,w,20,9,c,true,'center');}
function step(s,x,y,w,h,num,title,body,fill,accent){box(s,x,y,w,h,'#FFFFFF','#E5DCD4',true);box(s,x+16,y+17,48,35,fill,'none',true);t(s,num,x+16,y+20,48,24,10,accent,true,'center');t(s,title,x+76,y+17,w-94,24,14,navy,true);t(s,body,x+22,y+54,w-44,h-65,10,muted);}
const p=Presentation.create({slideSize:{width:W,height:H}});

// Slide 1: the complete route
{
 const s=p.slides.add();s.background.fill=cream;
 box(s,0,0,W,14,orange);t(s,'UNIC end-to-end demo flow',54,37,700,42,29,navy,true);t(s,'Use this route to explain the live handoffs from a farmer request to policy or claim outcome.',55,82,900,25,13,muted);
 const lanes=[['1. REQUEST',paleBlue,blue],['2. ASSIGN',paleOrange,orange],['3. FIELD WORK',paleGreen,green],['4. REVIEW & DECIDE',palePurple,purple]];
 lanes.forEach((l,i)=>{const x=48+i*301;box(s,x,132,276,42,l[1],'none',true);t(s,l[0],x+18,143,240,18,11,l[2],true);});
 step(s,48,194,276,138,'01','Farmer / Attender','Registers cattle or raises a request:\nnew insurance, renewal, transfer, service or postmortem.',paleBlue,blue);
 step(s,349,194,276,138,'02','Assigner','Sees only requests in the same MPCS.\nAssigns a Vet or Extension Agent and optional visit schedule.',paleOrange,orange);
 step(s,650,169,276,188,'03A','Extension Agent','Enrollment / renewal / transfer:\nGPS, cattle details, ear tag, photos, reference details and insured amount.\nSubmits → policy becomes active.',paleGreen,green);
 step(s,951,169,276,188,'03B','Veterinarian','Service or postmortem:\nexamines animal, validates muzzle, adds photos, report and signatures.\nSubmits → Camp review.',paleGreen,green);
 ln(s,324,263,349,263,orange,3);ln(s,625,263,650,263,orange,3);ln(s,926,263,951,263,orange,3);
 step(s,650,430,276,145,'04','Camp In-charge','Reviews the submitted postmortem report.\nCan request correction / re-examination or approve it for final decision.',palePurple,purple);
 step(s,951,430,276,145,'05','Senior Officer','Reviews evidence, policy and recommended amount.\nApproves or rejects the claim; approval creates settlement outcome.',palePurple,purple);
 ln(s,788,357,788,430,purple,3);ln(s,926,502,951,502,purple,3);
 box(s,48,602,1178,68,navy,'none',true);t(s,'Every completed action updates the same case: Farmer sees status & PDFs • Assigner sees completed work • Field role sees task closure • Review roles see current evidence.',70,619,1130,34,11,'#FFFFFF',true,'center');
}

// Slide 2: decision paths and live status
{
 const s=p.slides.add();s.background.fill=cream;
 box(s,0,0,W,14,orange);t(s,'What to show during the demo',54,37,700,42,29,navy,true);t(s,'Follow one request through the cards below and point out the status changes seen by each role.',55,82,900,25,13,muted);
 const rows=[
  ['Enrollment / renewal / transfer','Farmer → Assigner → Extension Agent','REQUEST SUBMITTED → EA ASSIGNED → IN PROGRESS → POLICY ACTIVE','Farmer: animal and policy PDF • Assigner: completed work • EA: task completed',paleBlue,blue],
  ['Service visit','Farmer / Attender → Assigner → Vet or Extension Agent','REQUEST SUBMITTED → ASSIGNED → IN PROGRESS → RESOLVED','Farmer: service status • Assigner: completed work • Field role: completed task',paleOrange,orange],
  ['Postmortem claim','Farmer / Attender → Assigner → Vet → Camp → Senior Officer','CLAIM REPORTED → VET ASSIGNED → CAMP REVIEW → IN REVIEW → APPROVED / REJECTED','Farmer: claim timeline, evidence links and settlement PDF when approved',palePurple,purple]
 ];
 rows.forEach((r,i)=>{const y=153+i*151;box(s,55,y,1170,126,'#FFFFFF','#E5DCD4',true);box(s,55,y,10,126,r[4]);t(s,r[0],86,y+18,290,26,14,navy,true);t(s,r[1],86,y+54,320,25,11,muted);chip(s,r[2],438,y+17,520,r[4],r[5]);t(s,r[3],438,y+56,710,42,11,ink,false);});
 box(s,55,634,1170,38,paleGreen,'none',true);t(s,'Decision rule: only pending review requests show decision controls. Approved, rejected and completed cases are read-only and retain their audit history.',78,644,1125,18,11,green,true,'center');
}

await fs.mkdir(DIR,{recursive:true});const draft=path.join(DIR,'unic-demo-flow-chart-draft.pptx');
for(const [i,s] of p.slides.items.entries()){const png=await p.export({slide:s,format:'png',scale:1});await save(png,path.join(DIR,`demo-flow-${i+1}.png`));}
const out=await PresentationFile.exportPptx(p);await out.save(draft);await fs.copyFile(draft,OUT);console.log(OUT);
