import React, { useState } from 'react';
import { complianceApi } from '../../api';
const SEVERITIES=[
  { value: 'INFO', label: 'Info' },
  { value: 'FLAG', label: 'Flag' },
  { value: 'BLOCK', label: 'Block' },
];
export default function PolicyRulesPage() {
  const [programId,setProgramId]=useState(''); const [rules,setRules]=useState(null); const [loading,setLoading]=useState(false);
  const [modal,setModal]=useState(false); const [saving,setSaving]=useState(false); const [error,setError]=useState('');
  const [form,setForm]=useState({ruleName:'',ruleExpression:'',severity:'FLAG'});
  const load=async(e)=>{e.preventDefault();setLoading(true);
    try{const r=await complianceApi.getRules(programId);setRules(r.data.data||[]);}
    catch(err){alert(err.response?.data?.message??'Failed');}finally{setLoading(false);}};
  const submit=async(e)=>{e.preventDefault();setSaving(true);setError('');
    try{await complianceApi.createRule(programId,form);setModal(false);setForm({ruleName:'',ruleExpression:'',severity:'FLAG'});
      const r=await complianceApi.getRules(programId);setRules(r.data.data||[]);}
    catch(err){
      const apiMessage = err.response?.data?.message ?? 'Failed';
      const validationErrors = err.response?.data?.errors ? Object.values(err.response.data.errors).join(' ') : '';
      setError([apiMessage, validationErrors].filter(Boolean).join(' '));
    }finally{setSaving(false);}};
  const f=k=>e=>setForm(p=>({...p,[k]:e.target.value}));
  return(<>
    <div className="cc-page-header"><div><div className="cc-page-title">📜 Policy Rules</div><div className="cc-page-sub">Configure policy rules per program</div></div></div>
    <div className="cc-card" style={{marginBottom:18}}><div className="cc-card-body">
      <form onSubmit={load} style={{display:'flex',gap:10,alignItems:'flex-end'}}>
        <div><label className="cc-label">Program ID</label>
          <input className="cc-input" type="number" value={programId} onChange={e=>setProgramId(e.target.value)} required style={{width:200}} placeholder="Enter program ID"/></div>
        <button type="submit" className="cc-btn cc-btn-primary" disabled={loading}>{loading?'Loading…':'Load Rules'}</button>
      </form></div></div>
    {rules!==null&&<>
      <div className="cc-page-header" style={{marginBottom:12}}>
        <div><div className="cc-page-title" style={{fontSize:'1rem'}}>Rules for Program #{programId}</div></div>
        <button className="cc-btn cc-btn-primary" onClick={()=>setModal(true)}>➕ Add Rule</button></div>
      <div className="cc-card"><div className="cc-card-body">
        {!rules.length?<div className="cc-empty"><div className="cc-empty-icon">📜</div><p>No rules configured for this program.</p></div>
        :<div className="cc-table-wrap"><table className="cc-table">
          <thead><tr><th>Rule ID</th><th>Expression</th><th>Severity</th><th>Status</th></tr></thead>
          <tbody>{rules.map(r=><tr key={r.ruleId}><td>#{r.ruleId}</td>
            <td><code style={{fontSize:'0.82rem',background:'#f3f4f6',padding:'2px 8px',borderRadius:4}}>{r.ruleExpression}</code></td>
            <td><span className={`cc-badge ${r.severity?.toLowerCase()}`}>{r.severity}</span></td>
            <td><span className={`cc-badge ${r.status?.toLowerCase()}`}>{r.status}</span></td></tr>)}
          </tbody></table></div>}
      </div></div></>}
    {modal&&<div className="cc-modal-overlay" onClick={e=>e.target===e.currentTarget&&setModal(false)}><div className="cc-modal">
      <div className="cc-modal-header"><span className="cc-modal-title">Add Policy Rule</span>
        <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={()=>setModal(false)}>✕</button></div>
      <form onSubmit={submit}><div className="cc-modal-body">
        {error&&<div className="cc-alert cc-alert-error" style={{marginBottom:12}}>{error}</div>}
        <div className="cc-form-group"><label className="cc-label">Rule Name *</label>
          <input className="cc-input" value={form.ruleName} onChange={f('ruleName')} required placeholder='e.g. Amount threshold'/></div>
        <div className="cc-form-group"><label className="cc-label">Rule Expression *</label>
          <input className="cc-input" value={form.ruleExpression} onChange={f('ruleExpression')} required placeholder='e.g. amount > 10000'/></div>
        <div className="cc-form-group"><label className="cc-label">Severity</label>
          <select className="cc-select" value={form.severity} onChange={f('severity')}>
            {SEVERITIES.map(s=><option key={s.value} value={s.value}>{s.label}</option>)}</select></div>
      </div><div className="cc-modal-footer">
        <button type="button" className="cc-btn cc-btn-outline" onClick={()=>setModal(false)}>Cancel</button>
        <button type="submit" className="cc-btn cc-btn-primary" disabled={saving}>{saving?'Saving…':'Add Rule'}</button>
      </div></form></div></div>}
  </>);}
