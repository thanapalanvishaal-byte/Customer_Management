import React, { useState, useRef } from 'react';
import { customerApi } from '../services/api';
import { toast } from 'react-toastify';

export default function BulkImport({ onComplete }) {
  const [file, setFile]       = useState(null);
  const [result, setResult]   = useState(null);
  const [loading, setLoading] = useState(false);
  const [progress, setProgress] = useState('');
  const fileRef = useRef();

  const handleFile = (e) => {
    const f = e.target.files[0];
    if (!f) return;
    if (!f.name.endsWith('.xlsx')) {
      toast.error('Only .xlsx files are supported');
      return;
    }
    setFile(f); setResult(null);
  };

  const handleImport = async () => {
    if (!file) return;
    setLoading(true);
    setProgress('Uploading file…');
    try {
      const r = await customerApi.bulkImport(file);
      setResult(r.data);
      toast.success(`Import complete: ${r.data.successCount} created`);
      if (onComplete) onComplete();
    } catch (e) {
      toast.error('Import failed: ' + e.message);
    } finally {
      setLoading(false);
      setProgress('');
    }
  };

  return (
    <div className="bulk-import">
      <h2>Bulk Import Customers</h2>
      <div className="import-info">
        <p>Upload an <strong>.xlsx</strong> file with the following columns:</p>
        <table className="template-table">
          <thead><tr><th>A: Name</th><th>B: Date of Birth (yyyy-MM-dd)</th><th>C: NIC Number</th></tr></thead>
          <tbody><tr><td>Amal Perera</td><td>1990-03-15</td><td>900745123V</td></tr></tbody>
        </table>
        <p className="note">Row 1 is treated as a header and skipped. Supports up to 1,000,000 rows using streaming.</p>
      </div>

      <div
        className={`drop-zone ${file ? 'has-file' : ''}`}
        onClick={() => fileRef.current.click()}
        onDragOver={e => e.preventDefault()}
        onDrop={e => { e.preventDefault(); setFile(e.dataTransfer.files[0]); }}
      >
        <input type="file" ref={fileRef} accept=".xlsx" onChange={handleFile} style={{ display: 'none' }} />
        {file
          ? <><div className="file-icon">📊</div><div>{file.name}</div><div className="file-size">{(file.size / 1024 / 1024).toFixed(2)} MB</div></>
          : <><div className="upload-icon">⬆️</div><div>Click or drag &amp; drop your .xlsx file here</div></>}
      </div>

      {file && (
        <button className="btn-primary import-btn" onClick={handleImport} disabled={loading}>
          {loading ? (progress || 'Processing…') : `Import ${file.name}`}
        </button>
      )}

      {loading && (
        <div className="import-progress">
          <div className="spinner" />
          <p>Processing large files may take several minutes. Please wait…</p>
        </div>
      )}

      {result && (
        <div className="import-result">
          <h3>Import Result</h3>
          <div className="result-stats">
            <div className="stat stat-total"><span>{result.totalRows}</span><label>Total Rows</label></div>
            <div className="stat stat-success"><span>{result.successCount}</span><label>Created</label></div>
            <div className="stat stat-fail"><span>{result.failCount}</span><label>Failed</label></div>
          </div>
          {result.errors && result.errors.length > 0 && (
            <div className="error-list">
              <h4>Errors (first {result.errors.length}):</h4>
              <ul>{result.errors.map((e, i) => <li key={i}>{e}</li>)}</ul>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
