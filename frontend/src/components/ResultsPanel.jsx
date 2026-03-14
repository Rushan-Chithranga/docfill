import React from 'react';
import { CheckCircle, XCircle, AlertTriangle, Download, FileText } from 'lucide-react';
import { api } from '../services/api';

export function ResultsPanel({ result, onReset }) {
  if (!result) return null;

  const successRate = result.totalRecords > 0
    ? Math.round((result.processedRecords / result.totalRecords) * 100)
    : 0;

  const handleDownload = () => {
    window.location.href = api.downloadUrl(result.downloadToken);
  };

  return (
    <div style={{ marginTop: 32 }}>
      <div style={{
        display: 'flex', alignItems: 'center', gap: 12,
        padding: '16px 20px',
        borderRadius: '12px 12px 0 0',
        background: result.success ? '#f0fdf4' : '#fef2f2',
        border: `1px solid ${result.success ? '#bbf7d0' : '#fecaca'}`,
        borderBottom: 'none'
      }}>
        {result.success
          ? <CheckCircle size={22} color="#16a34a" />
          : <XCircle size={22} color="#dc2626" />}
        <div>
          <p style={{ margin: 0, fontWeight: 700, color: result.success ? '#15803d' : '#dc2626', fontSize: 15 }}>
            {result.success ? 'Processing Complete' : 'Processing Failed'}
          </p>
          <p style={{ margin: 0, fontSize: 13, color: result.success ? '#4ade80' : '#f87171' }}>
            {result.message}
          </p>
        </div>
      </div>

      <div style={{
        display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)',
        border: '1px solid #e5e7eb', borderTop: 'none',
        background: '#fff'
      }}>
        {[
          { label: 'Total Records', value: result.totalRecords, color: '#374151' },
          { label: 'Processed', value: result.processedRecords, color: '#16a34a' },
          { label: 'Failed', value: result.failedRecords, color: result.failedRecords > 0 ? '#dc2626' : '#9ca3af' }
        ].map((s, i) => (
          <div key={i} style={{
            padding: '16px', textAlign: 'center',
            borderRight: i < 2 ? '1px solid #e5e7eb' : 'none'
          }}>
            <p style={{ margin: 0, fontSize: 28, fontWeight: 800, color: s.color, fontVariantNumeric: 'tabular-nums' }}>
              {s.value}
            </p>
            <p style={{ margin: 0, fontSize: 12, color: '#6b7280', marginTop: 2 }}>{s.label}</p>
          </div>
        ))}
      </div>

      <div style={{
        border: '1px solid #e5e7eb', borderTop: 'none',
        padding: '12px 20px', background: '#fff'
      }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 6 }}>
          <span style={{ fontSize: 12, color: '#6b7280' }}>Success rate</span>
          <span style={{ fontSize: 12, fontWeight: 600, color: successRate === 100 ? '#16a34a' : '#d97706' }}>
            {successRate}%
          </span>
        </div>
        <div style={{ height: 6, background: '#f3f4f6', borderRadius: 99 }}>
          <div style={{
            height: '100%', borderRadius: 99,
            width: `${successRate}%`,
            background: successRate === 100 ? '#22c55e' : '#f59e0b',
            transition: 'width 0.6s ease'
          }} />
        </div>
      </div>

      {result.errors && result.errors.length > 0 && (
        <div style={{
          border: '1px solid #fde68a', borderTop: 'none',
          background: '#fffbeb', padding: '12px 20px'
        }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginBottom: 8 }}>
            <AlertTriangle size={14} color="#d97706" />
            <span style={{ fontSize: 13, fontWeight: 600, color: '#92400e' }}>
              {result.errors.length} error{result.errors.length > 1 ? 's' : ''}
            </span>
          </div>
          <ul style={{ margin: 0, padding: '0 0 0 18px' }}>
            {result.errors.map((e, i) => (
              <li key={i} style={{ fontSize: 12, color: '#78350f', marginBottom: 2 }}>{e}</li>
            ))}
          </ul>
        </div>
      )}

      <div style={{
        border: '1px solid #e5e7eb', borderTop: 'none',
        borderRadius: '0 0 12px 12px',
        padding: '16px 20px',
        background: '#f9fafb',
        display: 'flex', gap: 10
      }}>
        {result.downloadToken && (
          <button onClick={handleDownload} style={{
            display: 'flex', alignItems: 'center', gap: 8,
            padding: '10px 20px', borderRadius: 8, border: 'none',
            background: '#1a56db', color: '#fff', fontWeight: 600,
            fontSize: 14, cursor: 'pointer'
          }}>
            <Download size={16} />
            Download ZIP ({result.processedRecords} files)
          </button>
        )}
        <button onClick={onReset} style={{
          padding: '10px 20px', borderRadius: 8,
          border: '1px solid #d1d5db', background: '#fff',
          color: '#374151', fontWeight: 500, fontSize: 14, cursor: 'pointer'
        }}>
          Process Another Batch
        </button>
      </div>
    </div>
  );
}
