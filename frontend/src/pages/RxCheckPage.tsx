import { useEffect, useState, type FormEvent } from 'react';
import api from '../api/client';

interface Prescription { id:string; patientName:string; doctorName:string; prescriptionDate:string; status:string }

export default function RxCheckPage() {
  const [items,setItems]=useState<Prescription[]>([]); const [loading,setLoading]=useState(true); const [message,setMessage]=useState('');
  const [form,setForm]=useState({patientName:'',patientPhone:'',patientAddress:'',doctorName:'',doctorRegNo:'',doctorClinic:'',prescriptionDate:new Date().toISOString().slice(0,10),medicineId:'',dosage:'Once daily',quantity:'1'});
  const load=()=>api.get('/rxcheck/prescriptions').then(r=>setItems(r.data?.data||[])).finally(()=>setLoading(false));
  useEffect(()=>{load()},[]);
  const submit=async(e:FormEvent)=>{e.preventDefault();setMessage('');try{await api.post('/rxcheck/prescriptions',{...form,prescriptionDate:form.prescriptionDate,items:[{medicineId:form.medicineId,dosageInstructions:form.dosage,quantityPrescribed:Number(form.quantity)}]});setMessage('Prescription submitted for pharmacist verification.');setForm({...form,patientName:'',medicineId:''});load()}catch(err:any){setMessage(err?.response?.data?.message||'Unable to submit prescription.')}};
  const verify=async(id:string,status:string)=>{try{await api.post(`/rxcheck/prescriptions/${id}/verify`,{status,notes:`${status} from interactive RxCheck dashboard`});setMessage(`Prescription ${status.toLowerCase()}.`);load()}catch(err:any){setMessage(err?.response?.data?.message||'Verification failed. Pharmacist role may be required.')}};
  return <div className="page"><div className="page-heading"><div><span className="eyebrow">Prescription compliance</span><h1>RxCheck</h1></div></div>
    {message&&<div className="alert">{message}</div>}
    <div className="grid two"><form className="panel" onSubmit={submit}><h2>New prescription</h2><div className="form-grid">
      <label>Patient name<input value={form.patientName} onChange={e=>setForm({...form,patientName:e.target.value})} required/></label>
      <label>Patient phone<input value={form.patientPhone} onChange={e=>setForm({...form,patientPhone:e.target.value})}/></label>
      <label>Patient address<input value={form.patientAddress} onChange={e=>setForm({...form,patientAddress:e.target.value})}/></label>
      <label>Doctor name<input value={form.doctorName} onChange={e=>setForm({...form,doctorName:e.target.value})} required/></label>
      <label>Doctor registration<input value={form.doctorRegNo} onChange={e=>setForm({...form,doctorRegNo:e.target.value})} required/></label>
      <label>Prescription date<input type="date" value={form.prescriptionDate} onChange={e=>setForm({...form,prescriptionDate:e.target.value})} required/></label>
      <label>Medicine ID<input value={form.medicineId} onChange={e=>setForm({...form,medicineId:e.target.value})} placeholder="UUID from catalogue" required/></label>
      <label>Dosage<input value={form.dosage} onChange={e=>setForm({...form,dosage:e.target.value})} required/></label>
      <label>Quantity<input type="number" min="1" value={form.quantity} onChange={e=>setForm({...form,quantity:e.target.value})} required/></label>
    </div><button className="primary-button">Submit prescription</button></form>
    <section className="panel"><h2>Verification queue</h2>{loading?<div className="empty">Loading prescriptions...</div>:items.length===0?<div className="empty">No prescriptions yet.</div>:<div className="data-list">{items.map(p=><div className="data-row" key={p.id}><div><strong>{p.patientName}</strong><small>Dr. {p.doctorName} • {p.prescriptionDate}</small></div><div className="row-actions"><span className={`badge ${p.status.toLowerCase()}`}>{p.status}</span>{p.status==='PENDING_VERIFICATION'&&<><button className="small success" onClick={()=>verify(p.id,'VERIFIED')}>Verify</button><button className="small danger" onClick={()=>verify(p.id,'REJECTED')}>Reject</button></>}</div></div>)}</div>}</section></div></div>;
}
