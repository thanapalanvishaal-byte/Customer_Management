import React, { useState } from 'react';
import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import CustomerTable  from './components/CustomerTable';
import CustomerForm   from './components/CustomerForm';
import CustomerDetail from './components/CustomerDetail';
import BulkImport     from './components/BulkImport';
import './App.css';

const VIEW = { LIST: 'LIST', CREATE: 'CREATE', EDIT: 'EDIT', DETAIL: 'DETAIL', BULK: 'BULK' };

export default function App() {
  const [view, setView]             = useState(VIEW.LIST);
  const [selectedId, setSelectedId] = useState(null);
  const [refresh, setRefresh]       = useState(0);

  const goList   = () => { setView(VIEW.LIST); setSelectedId(null); setRefresh(r => r + 1); };
  const goCreate = () => { setView(VIEW.CREATE); setSelectedId(null); };
  const goEdit   = (id) => { setView(VIEW.EDIT); setSelectedId(id); };
  const goDetail = (id) => { setView(VIEW.DETAIL); setSelectedId(id); };
  const goBulk   = () => setView(VIEW.BULK);

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="logo">
          <span className="logo-icon">👥</span>
          <span className="logo-text">CMS</span>
        </div>
        <nav>
          <button className={`nav-item ${view === VIEW.LIST ? 'active' : ''}`} onClick={goList}>
            📋 Customers
          </button>
          <button className={`nav-item ${view === VIEW.CREATE ? 'active' : ''}`} onClick={goCreate}>
            ➕ New Customer
          </button>
          <button className={`nav-item ${view === VIEW.BULK ? 'active' : ''}`} onClick={goBulk}>
            📤 Bulk Import
          </button>
        </nav>
      </aside>

      <main className="main-content">
        {view === VIEW.LIST && (
          <div className="page">
            <div className="page-header">
              <h1>Customers</h1>
              <div className="header-actions">
                <button className="btn-secondary" onClick={goBulk}>📤 Bulk Import</button>
                <button className="btn-primary" onClick={goCreate}>+ New Customer</button>
              </div>
            </div>
            <CustomerTable
              onView={goDetail}
              onEdit={goEdit}
              refreshTrigger={refresh}
            />
          </div>
        )}

        {view === VIEW.CREATE && (
          <div className="page">
            <CustomerForm onSuccess={goList} onCancel={goList} />
          </div>
        )}

        {view === VIEW.EDIT && (
          <div className="page">
            <CustomerForm customerId={selectedId} onSuccess={goList} onCancel={goList} />
          </div>
        )}

        {view === VIEW.DETAIL && (
          <div className="page">
            <CustomerDetail
              customerId={selectedId}
              onEdit={goEdit}
              onBack={goList}
            />
          </div>
        )}

        {view === VIEW.BULK && (
          <div className="page">
            <BulkImport onComplete={goList} />
          </div>
        )}
      </main>

      <ToastContainer position="bottom-right" autoClose={3000} />
    </div>
  );
}
