import React, { useState, useEffect, useCallback } from 'react';
import { customerApi } from '../services/api';
import { toast } from 'react-toastify';

export default function CustomerTable({ onView, onEdit, refreshTrigger }) {
  const [data, setData]       = useState({ content: [], totalElements: 0, totalPages: 0 });
  const [page, setPage]       = useState(0);
  const [search, setSearch]   = useState('');
  const [loading, setLoading] = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    customerApi.list({ page, size: 20, search: search || undefined })
      .then(r => setData(r.data))
      .catch(e => toast.error(e.message))
      .finally(() => setLoading(false));
  }, [page, search]);

  useEffect(() => { load(); }, [load, refreshTrigger]);

  // Reset to page 0 on search
  useEffect(() => { setPage(0); }, [search]);

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Delete customer "${name}"?`)) return;
    try {
      await customerApi.delete(id);
      toast.success('Customer deleted');
      load();
    } catch (e) {
      toast.error(e.message);
    }
  };

  return (
    <div className="customer-table-container">
      <div className="table-toolbar">
        <input
          className="search-input"
          placeholder="🔍 Search by name or NIC..."
          value={search}
          onChange={e => setSearch(e.target.value)}
        />
        <span className="result-count">{data.totalElements} records</span>
      </div>

      {loading && <div className="loading-bar" />}

      <table className="customer-table">
        <thead>
          <tr>
            <th>#</th>
            <th>Name</th>
            <th>NIC Number</th>
            <th>Date of Birth</th>
            <th>Primary Mobile</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {data.content.length === 0 && !loading && (
            <tr><td colSpan={6} className="empty">No customers found.</td></tr>
          )}
          {data.content.map((c, idx) => (
            <tr key={c.id} onClick={() => onView(c.id)} className="table-row-clickable">
              <td>{page * 20 + idx + 1}</td>
              <td><strong>{c.name}</strong></td>
              <td><code>{c.nicNumber}</code></td>
              <td>{c.dateOfBirth}</td>
              <td>{c.primaryMobile || '—'}</td>
              <td onClick={e => e.stopPropagation()} className="action-cell">
                <button className="btn-icon btn-edit" title="Edit" onClick={() => onEdit(c.id)}>✏️</button>
                <button className="btn-icon btn-delete" title="Delete" onClick={() => handleDelete(c.id, c.name)}>🗑️</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {data.totalPages > 1 && (
        <div className="pagination">
          <button disabled={page === 0} onClick={() => setPage(p => p - 1)}>‹ Prev</button>
          <span>Page {page + 1} of {data.totalPages}</span>
          <button disabled={page >= data.totalPages - 1} onClick={() => setPage(p => p + 1)}>Next ›</button>
        </div>
      )}
    </div>
  );
}
