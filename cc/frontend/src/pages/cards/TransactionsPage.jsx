import React, { useEffect, useState } from 'react';
import { txnApi, cardsApi } from '../../api';
import { useAuth } from '../../context/AuthContext';

export default function TransactionsPage() {
  const { user } = useAuth();
  const isAdmin = ['ADMIN','CORP_ADMIN','ISSUER_OPS','FINANCE'].includes(user?.role);

  const [myCards, setMyCards] = useState([]);
  const [cardId, setCardId] = useState('');
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [txnModal, setTxnModal] = useState(false);
  const [txnSaving, setTxnSaving] = useState(false);
  const [receiptModal, setReceiptModal] = useState(null);
  const [receiptFile, setReceiptFile] = useState(null);
  const [receiptSaving, setReceiptSaving] = useState(false);
  const [txnForm, setTxnForm] = useState({
    cardAccountId: '', txnDate: new Date().toISOString().slice(0,10),
    amount: '', currency: 'INR', merchantName: '', merchantCountry: 'IN', mcc: ''
  });

  useEffect(() => {
    if (isAdmin) {
      // Admin sees all transactions
      loadAllTxns(0);
    } else {
      // Employee sees their own card transactions
      cardsApi.getMyAccounts().then(r => {
        const cards = r.data.data?.content || [];
        setMyCards(cards);
        if (cards.length > 0) {
          const active = cards.find(c => c.status === 'ACTIVE') || cards[0];
          setCardId(String(active.cardAccountId));
          setTxnForm(p => ({ ...p, cardAccountId: String(active.cardAccountId) }));
          loadTxns(active.cardAccountId, 0);
        }
      }).catch(() => {});
    }
  }, []);

  const loadAllTxns = (p = 0) => {
    setLoading(true);
    txnApi.getAll(p).then(r => setData(r.data.data)).finally(() => setLoading(false));
  };

  const loadTxns = (cid, p = 0) => {
    if (!cid) return;
    setLoading(true);
    txnApi.getByCard(cid, p).then(r => setData(r.data.data)).finally(() => setLoading(false));
  };

  const handleCardChange = (e) => {
    const val = e.target.value;
    setCardId(val);
    setTxnForm(p => ({ ...p, cardAccountId: val }));
    setPage(0);
    loadTxns(val, 0);
  };

  const addTransaction = async (e) => {
    e.preventDefault(); setTxnSaving(true);
    try {
      await txnApi.simulate({ ...txnForm, cardAccountId: +txnForm.cardAccountId, amount: +txnForm.amount });
      setTxnModal(false);
      setTxnForm(p => ({ ...p, amount: '', merchantName: '', merchantCountry: 'IN', mcc: '' }));
      isAdmin ? loadAllTxns(0) : loadTxns(cardId, 0);
      alert('Transaction added successfully!');
    } catch (err) { alert(err.response?.data?.message ?? 'Failed'); }
    finally { setTxnSaving(false); }
  };

  const attachReceipt = async (e) => {
    e.preventDefault();
    if (!receiptFile) { alert('Please select a file'); return; }
    setReceiptSaving(true);
    try {
      await txnApi.uploadReceipt(receiptModal.txnId, receiptFile);
      setReceiptModal(null); setReceiptFile(null);
      isAdmin ? loadAllTxns(page) : loadTxns(cardId, page);
      alert('Receipt uploaded successfully!');
    } catch (err) { alert(err.response?.data?.message ?? 'Failed to upload receipt'); }
    finally { setReceiptSaving(false); }
  };

  const tf = k => e => setTxnForm(p => ({ ...p, [k]: e.target.value }));

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">💸 Transactions</div>
        <div className="cc-page-sub">{isAdmin ? 'All employee card transactions' : 'Your card transactions'}</div>
      </div>
      {!isAdmin && <button className="cc-btn cc-btn-primary" onClick={() => setTxnModal(true)}>➕ Add Transaction</button>}
    </div>

    {/* Card Selector - Employee only */}
    {!isAdmin && <div className="cc-card" style={{ marginBottom: 18 }}><div className="cc-card-body">
      {myCards.length > 0 ? (
        <div><label className="cc-label">Select Card</label>
          <select className="cc-select" value={cardId} onChange={handleCardChange} style={{ width: 340 }}>
            {myCards.map(c => <option key={c.cardAccountId} value={c.cardAccountId}>
              {c.cardRef} — ₹{parseFloat(c.creditLimit).toLocaleString()} ({c.status})
            </option>)}
          </select>
        </div>
      ) : (
        <div className="cc-empty" style={{ padding: '8px 0' }}>
          <p>No active cards. Request and activate a card first.</p>
        </div>
      )}
    </div></div>}

    {/* Transactions Table */}
    {data && <div className="cc-card"><div className="cc-card-body">
      {!data.content?.length
        ? <div className="cc-empty"><div className="cc-empty-icon">💸</div>
            <p>No transactions found.</p>
          </div>
        : <><div className="cc-table-wrap"><table className="cc-table">
            <thead><tr>
              <th>Txn ID</th>
              {isAdmin && <th>Card</th>}
              <th>Date</th><th>Merchant</th><th>MCC</th><th>Amount</th><th>Status</th><th>Receipt</th>
            </tr></thead>
            <tbody>{data.content.map(t => <tr key={t.txnId}>
              <td><strong>#{t.txnId}</strong></td>
              {isAdmin && <td style={{ fontSize: '0.8rem', color: '#6b7280' }}>Card #{t.cardAccountId}</td>}
              <td style={{ fontSize: '0.8rem', color: '#6b7280' }}>{t.txnDate}</td>
              <td>
                <div><strong>{t.merchantName}</strong></div>
                <div style={{ fontSize: '0.75rem', color: '#9ca3af' }}>{t.merchantCountry}</div>
              </td>
              <td><span className="cc-chip">{t.mcc || '—'}</span></td>
              <td>
                <strong>₹{parseFloat(t.amount).toLocaleString()}</strong>
                <span style={{ color: '#6b7280', fontSize: '0.78rem' }}> {t.currency}</span>
              </td>
              <td><span className={`cc-badge ${t.status?.toLowerCase()}`}>{t.status}</span></td>
              <td>
                {t.receiptAttached
                  ? <span style={{ color: '#059669', fontSize: '0.85rem', fontWeight: 500 }}>✅ Added</span>
                  : !isAdmin
                    ? <button className="cc-btn cc-btn-outline cc-btn-sm"
                        onClick={() => { setReceiptModal(t); setReceiptFile(null); }}>
                        📎 Add Receipt
                      </button>
                    : <span style={{ color: '#e02424', fontSize: '0.85rem' }}>❌ Missing</span>
                }
              </td>
            </tr>)}</tbody>
          </table></div>
          {data.totalPages > 1 && <div className="cc-pagination">
            <button className="cc-page-btn" disabled={page === 0}
              onClick={() => { setPage(p => p-1); isAdmin ? loadAllTxns(page-1) : loadTxns(cardId, page-1); }}>‹</button>
            <span style={{ fontSize: '0.85rem', color: '#6b7280' }}>Page {page+1}/{data.totalPages}</span>
            <button className="cc-page-btn" disabled={page >= data.totalPages-1}
              onClick={() => { setPage(p => p+1); isAdmin ? loadAllTxns(page+1) : loadTxns(cardId, page+1); }}>›</button>
          </div>}</>}
    </div></div>}

    {/* Add Transaction Modal - Employee only */}
    {txnModal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setTxnModal(false)}>
      <div className="cc-modal">
        <div className="cc-modal-header">
          <span className="cc-modal-title">➕ Add Transaction</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setTxnModal(false)}>✕</button>
        </div>
        <form onSubmit={addTransaction}><div className="cc-modal-body">
          <div className="cc-form-group"><label className="cc-label">Card *</label>
            <select className="cc-select" value={txnForm.cardAccountId} onChange={tf('cardAccountId')} required>
              <option value="">Select Card</option>
              {myCards.map(c => <option key={c.cardAccountId} value={c.cardAccountId}>
                {c.cardRef} — ₹{parseFloat(c.creditLimit).toLocaleString()}
              </option>)}
            </select></div>
          <div className="cc-form-group"><label className="cc-label">Date *</label>
            <input className="cc-input" type="date" value={txnForm.txnDate} onChange={tf('txnDate')} required /></div>
          <div style={{ display: 'flex', gap: 10 }}>
            <div className="cc-form-group" style={{ flex: 2 }}><label className="cc-label">Amount *</label>
              <input className="cc-input" type="number" step="0.01" value={txnForm.amount} onChange={tf('amount')} required placeholder="e.g. 3500" /></div>
            <div className="cc-form-group" style={{ flex: 1 }}><label className="cc-label">Currency</label>
              <select className="cc-select" value={txnForm.currency} onChange={tf('currency')}>
                {['INR','USD','EUR','GBP'].map(c => <option key={c}>{c}</option>)}
              </select></div>
          </div>
          <div className="cc-form-group"><label className="cc-label">Merchant Name *</label>
            <input className="cc-input" value={txnForm.merchantName} onChange={tf('merchantName')} required placeholder="e.g. Hotel Taj Chennai" /></div>
          <div style={{ display: 'flex', gap: 10 }}>
            <div className="cc-form-group" style={{ flex: 1 }}><label className="cc-label">Country</label>
              <input className="cc-input" value={txnForm.merchantCountry} onChange={tf('merchantCountry')} placeholder="e.g. IN" /></div>
            <div className="cc-form-group" style={{ flex: 1 }}><label className="cc-label">MCC Code</label>
              <input className="cc-input" value={txnForm.mcc} onChange={tf('mcc')} placeholder="e.g. 7011" /></div>
          </div>
        </div><div className="cc-modal-footer">
          <button type="button" className="cc-btn cc-btn-outline" onClick={() => setTxnModal(false)}>Cancel</button>
          <button type="submit" className="cc-btn cc-btn-primary" disabled={txnSaving}>
            {txnSaving ? 'Adding…' : '💸 Add Transaction'}
          </button>
        </div></form>
      </div></div>}

    {/* Upload Receipt Modal */}
    {receiptModal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setReceiptModal(null)}>
      <div className="cc-modal">
        <div className="cc-modal-header">
          <span className="cc-modal-title">📎 Upload Receipt — Txn #{receiptModal.txnId}</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => { setReceiptModal(null); setReceiptFile(null); }}>✕</button>
        </div>
        <form onSubmit={attachReceipt}><div className="cc-modal-body">
          <div style={{ background: '#f9fafb', borderRadius: 8, padding: '12px 14px', marginBottom: 16, fontSize: '0.88rem' }}>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 6 }}>
              <div><span style={{ color: '#6b7280' }}>Merchant:</span> <strong>{receiptModal.merchantName}</strong></div>
              <div><span style={{ color: '#6b7280' }}>Amount:</span> <strong>₹{parseFloat(receiptModal.amount).toLocaleString()}</strong></div>
              <div><span style={{ color: '#6b7280' }}>Date:</span> {receiptModal.txnDate}</div>
              <div><span style={{ color: '#6b7280' }}>MCC:</span> {receiptModal.mcc || '—'}</div>
            </div>
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Upload Receipt File *</label>
            <div style={{ border: '2px dashed #e5e7eb', borderRadius: 8, padding: 20, textAlign: 'center', cursor: 'pointer', background: receiptFile ? '#f0fdf4' : '#fafafa' }}
              onClick={() => document.getElementById('receipt-file-input').click()}>
              {receiptFile ? (
                <div>
                  <div style={{ fontSize: '2rem', marginBottom: 6 }}>✅</div>
                  <div style={{ fontWeight: 600, color: '#059669', fontSize: '0.9rem' }}>{receiptFile.name}</div>
                  <div style={{ color: '#6b7280', fontSize: '0.78rem', marginTop: 4 }}>{(receiptFile.size / 1024).toFixed(1)} KB — Click to change</div>
                </div>
              ) : (
                <div>
                  <div style={{ fontSize: '2rem', marginBottom: 6 }}>📎</div>
                  <div style={{ fontWeight: 500, color: '#374151', fontSize: '0.9rem' }}>Click to select file</div>
                  <div style={{ color: '#9ca3af', fontSize: '0.78rem', marginTop: 4 }}>JPG, PNG or PDF — Max 10MB</div>
                </div>
              )}
            </div>
            <input id="receipt-file-input" type="file" accept="image/jpeg,image/png,image/jpg,.pdf"
              onChange={e => setReceiptFile(e.target.files[0])}
              style={{ display: 'none' }} required />
          </div>
        </div><div className="cc-modal-footer">
          <button type="button" className="cc-btn cc-btn-outline" onClick={() => { setReceiptModal(null); setReceiptFile(null); }}>Cancel</button>
          <button type="submit" className="cc-btn cc-btn-primary" disabled={receiptSaving || !receiptFile}>
            {receiptSaving ? 'Uploading…' : '📎 Upload Receipt'}
          </button>
        </div></form>
      </div></div>}
  </>);
}