import fs from 'node:fs/promises';
import path from 'node:path';
import { Presentation, PresentationFile } from '@oai/artifact-tool';

const BUILD_DIR = '/Users/aakash/AndroidStudioProjects/CattleInsurance/.presentation-build';
const DRAFT = path.join(BUILD_DIR, 'cattle-insurance-workflow-draft.pptx');
const W = 1280, H = 720;
const navy = '#063765', blue = '#0788CC', orange = '#CE6038', cream = '#FBF6ED';
const ink = '#2B211F', muted = '#796E69', paleBlue = '#EAF6FC', paleOrange = '#FFF0E9';
const paleGreen = '#EAF6EC', green = '#287A39', palePurple = '#F3EDFA', purple = '#6C4C9D';

async function save(blob, file) { await fs.writeFile(file, new Uint8Array(await blob.arrayBuffer())); }
function box(s, x, y, w, h, fill, line = 'none', radius = false) { return s.shapes.add({ geometry: radius ? 'roundRect' : 'rect', position: { left:x, top:y, width:w, height:h }, fill, line:{ style:'solid', fill:line, width: line === 'none' ? 0 : 1 } }); }
function txt(s, value, x, y, w, h, size=18, color=ink, bold=false, align='left') { const z=s.shapes.add({ geometry:'textbox', position:{left:x,top:y,width:w,height:h},fill:'none',line:{style:'solid',fill:'none',width:0} }); z.text=value; z.text.style={fontFamily:'Arial',fontSize:`${size}pt`,color,bold,textAlign:align,verticalAlign:'middle',margin:0}; return z; }
function line(s,x1,y1,x2,y2,color,width=2){ s.shapes.add({geometry:'line',position:{left:x1,top:y1,width:x2-x1,height:y2-y1},fill:'none',line:{style:'solid',fill:color,width}}); }
function pill(s,label,x,y,w,fill,color){ box(s,x,y,w,28,fill,'none',true); txt(s,label,x,y+2,w,22,10,color,true,'center'); }
function heading(s,title,sub,page){ txt(s,title,68,50,1000,48,29,navy,true); txt(s,sub,68,102,1040,28,14,muted); txt(s,String(page).padStart(2,'0'),1160,656,54,20,10,muted,false,'right'); }
function phone(s,x,y,w,h,title,rows){ box(s,x,y,w,h,navy,'none',true); box(s,x+10,y+12,w-20,h-24,cream,'none',true); box(s,x+w/2-20,y+19,40,7,ink,'none',true); txt(s,title,x+28,y+50,w-56,25,12,navy,true); let yy=y+91; rows.forEach(([left,right,fill])=>{ box(s,x+25,yy,w-50,43,fill ?? '#FFFFFF','#E6DDD4',true); txt(s,left,x+39,yy+9,w-145,20,10,ink,true); if(right) txt(s,right,x+w-130,yy+9,88,20,10,blue,true,'right'); yy+=54; }); }

const p = Presentation.create({slideSize:{width:W,height:H}});

{
 const s=p.slides.add(); s.background.fill=cream;
 box(s,0,0,W,14,orange); box(s,0,621,W,99,navy);
 box(s,70,102,145,145,paleBlue,'none',true); txt(s,'U',70,115,145,110,84,blue,true,'center');
 txt(s,'UNIC',265,112,650,72,54,navy,true); txt(s,'Cattle Insurance System',270,193,570,34,22,orange,true);
 txt(s,'A governed field-to-decision experience for cattle insurance',270,253,670,40,20,ink,false);
 const stages=[['Farmer','Raise'],['Field team','Verify'],['Office','Review'],['Decision','Settle']];
 stages.forEach((v,i)=>{const x=270+i*210; box(s,x,363,180,96,'#FFFFFF','#E4DCD3',true); pill(s,String(i+1).padStart(2,'0'),x+18,378,36,i===3?paleOrange:paleBlue,i===3?orange:blue); txt(s,v[0],x+18,414,145,20,13,navy,true); txt(s,v[1],x+18,436,145,16,11,muted); if(i<3) line(s,x+180,405,x+210,405,orange,3);});
 txt(s,'WORKFLOW OVERVIEW  •  PRODUCT COMPARISON  •  AI-ASSISTED VERIFICATION',70,658,950,24,11,'#FFFFFF',true);
}

{
 const s=p.slides.add(); s.background.fill=cream; heading(s,'One case. One current state.','UNIC keeps people, evidence and decisions linked to a single operational record.',2);
 box(s,465,250,350,145,navy,'none',true); txt(s,'CASE RECORD',500,278,280,26,20,'#FFFFFF',true,'center'); txt(s,'Owner • animal • evidence • status • documents',500,320,280,24,12,'#C9E6F6',false,'center');
 const roles=[['Farmer / Attender','Registers an animal or raises a case',70,190,paleBlue,blue],['Assigner','Routes work to the right field role',70,453,paleOrange,orange],['Extension Agent / Vet','Completes verification or examination',875,190,paleGreen,green],['Camp / Senior Officer','Reviews, decides and authorises outcome',875,453,palePurple,purple]];
 roles.forEach(([title,body,x,y,fill,accent])=>{ box(s,x,y,320,122,'#FFFFFF','#E4DCD3',true); box(s,x+18,y+20,42,42,fill,'none',true); txt(s,'•',x+18,y+18,42,34,24,accent,true,'center'); txt(s,title,x+78,y+20,218,25,14,navy,true); txt(s,body,x+78,y+53,218,42,11,muted); line(s,x<300?x+320:x,y+61,x<300?465:815,y+61,accent,2); });
 pill(s,'THE CASE NEVER LEAVES THE AUDIT TRAIL',390,535,500,paleBlue,blue);
}

{
 const s=p.slides.add(); s.background.fill=cream; heading(s,'Enrollment: from request to active policy','The Extension Agent completes field verification while the farmer stays informed.',3);
 phone(s,798,154,340,455,'My Animals',[['New cattle request','Submitted',paleBlue],['Field verification','In progress','#FFFFFF'],['Policy issued','Active',paleGreen]]);
 const items=[['01','Raise request','New cattle, renewal or transfer request'],['02','Assign field work','Assigner chooses the Extension Agent'],['03','Verify in the field','GPS, animal record, ear tag and reference data'],['04','Issue policy','Insured amount, policy PDF and animal profile update']];
 items.forEach((it,i)=>{const y=170+i*104; pill(s,it[0],72,y,40,i===3?paleOrange:paleBlue,i===3?orange:blue); txt(s,it[1],132,y+1,460,24,16,navy,true); txt(s,it[2],132,y+30,500,22,12,muted); if(i<3) line(s,92,y+42,92,y+104,'#D7CFC6',2);});
 box(s,68,600,630,48,paleBlue,'none',true); txt(s,'Result: insured animal, live policy status, linked documents and reusable identity record',90,613,590,20,12,navy,true);
}

{
 const s=p.slides.add(); s.background.fill=cream; heading(s,'Postmortem claim: evidence before decision','A clear claim route protects the farmer and gives reviewers the complete record.',4);
 const steps=[['Report','Farmer or Attender reports death',paleOrange,orange],['Examine','Veterinarian captures examination and muzzle evidence',paleBlue,blue],['Review','Camp In-charge checks report and requests correction if needed',palePurple,purple],['Approve / reject','Senior Officer records final claim decision',paleGreen,green]];
 steps.forEach((v,i)=>{const x=68+i*284; box(s,x,215,250,285,'#FFFFFF','#E4DCD3',true); box(s,x+22,235,44,44,v[2],'none',true); txt(s,String(i+1),x+22,241,44,28,17,v[3],true,'center'); txt(s,v[0],x+22,302,205,26,18,navy,true); txt(s,v[1],x+22,343,205,65,12,muted); if(i<3) line(s,x+250,358,x+284,358,orange,3);});
 box(s,165,555,950,63,navy,'none',true); txt(s,'Evidence pack: signed report • photos • muzzle validation • location • policy and claim documents',195,575,890,24,15,'#FFFFFF',true,'center');
}

{
 const s=p.slides.add(); s.background.fill=cream; heading(s,'MooOn and UNIC: different strengths','A simple comparison for explaining the value each experience brings to cattle owners.',5);
 box(s,70,168,520,390,'#FFFFFF','#E4DCD3',true); box(s,690,168,520,390,'#FFFFFF','#E4DCD3',true);
 box(s,70,168,520,72,'#F1F3F5','none',true); box(s,690,168,520,72,paleBlue,'none',true);
 txt(s,'MooOn',102,188,260,32,22,navy,true); txt(s,'UNIC',722,188,260,32,22,navy,true);
 const moo=['Cattle-owner experience','Animal health and care context','Simple livestock journey']; const unic=['Role-based insurance workflow','Evidence, review and approval controls','Policy, claim and settlement record'];
 moo.forEach((v,i)=>{pill(s,`0${i+1}`,104,282+i*78,38,'#EEF2F5',navy); txt(s,v,160,282+i*78,365,30,15,ink,true);});
 unic.forEach((v,i)=>{pill(s,`0${i+1}`,724,282+i*78,38,paleBlue,blue); txt(s,v,780,282+i*78,365,30,15,ink,true);});
 txt(s,'UNIC adds governed handoffs, accountable decisions and insurance records to the field experience.',162,610,956,28,15,navy,true,'center');
}

{
 const s=p.slides.add(); s.background.fill=navy;
 txt(s,'AI-assisted checks. Human-led decisions.',70,72,900,52,32,'#FFFFFF',true);
 txt(s,'Automation strengthens the evidence; authorised staff keep control of enrollment, claims and payments.',72,132,820,28,15,'#C7E8F8');
 const checks=[['Muzzle validation','Supports identity confirmation against the enrolled animal',paleBlue,blue],['Photo quality guidance','Helps capture usable tag, animal and finding evidence',paleOrange,orange],['GPS confidence','Records location, accuracy and timestamp for field activity',paleGreen,green],['Document readiness','Keeps reports, signatures and PDFs attached to the case',palePurple,purple]];
 checks.forEach((c,i)=>{const col=i%2,row=Math.floor(i/2),x=70+col*565,y=235+row*150; box(s,x,y,525,120,'#FFFFFF','none',true); box(s,x+22,y+22,38,38,c[2],'none',true); txt(s,'✓',x+22,y+24,38,30,17,c[3],true,'center'); txt(s,c[0],x+80,y+20,390,25,16,navy,true); txt(s,c[1],x+80,y+56,390,40,11,muted); });
 box(s,70,570,1140,66,orange,'none',true); txt(s,'UNIC connects the farmer, field team and decision makers through one trusted operational journey.',100,589,1080,28,16,'#FFFFFF',true,'center');
}

await fs.mkdir(BUILD_DIR,{recursive:true});
for(const [i,slide] of p.slides.items.entries()){const png=await p.export({slide,format:'png',scale:1});await save(png,path.join(BUILD_DIR,`slide-${String(i+1).padStart(2,'0')}.png`));}
const out=await PresentationFile.exportPptx(p); await out.save(DRAFT); console.log(DRAFT);
