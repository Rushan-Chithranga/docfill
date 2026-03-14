import React, { useState } from 'react';
import { ChevronDown, ChevronUp, Info } from 'lucide-react';

const REQUIRED = ['patientId', 'firstName', 'lastName', 'dateOfBirth', 'gender'];
const OPTIONAL = [
  'nationalId', 'phone', 'email', 'address', 'city',
  'diagnosis', 'doctorName', 'visitDate', 'prescription',
  'bloodType', 'allergies', 'notes', 'insuranceNumber', 'department'
];

export function SchemaPanel() {
  const [open, setOpen] = useState(false);

  return (
    <div style={{
      border: '1px solid #e0e7ff', borderRadius: 12,
      background: '#f5f7ff', overflow: 'hidden', marginTop: 20
    }}>
      <button
        onClick={() => setOpen(v => !v)}
        style={{
          width: '100%', display: 'flex', alignItems: 'center', gap: 8,
          padding: '12px 16px', background: 'none', border: 'none',
          cursor: 'pointer', textAlign: 'left'
        }}
      >
        <Info size={15} color="#4f46e5" />
        <span style={{ flex: 1, fontWeight: 600, fontSize: 13, color: '#3730a3' }}>
          Excel Column Schema Reference
        </span>
        {open ? <ChevronUp size={15} color="#6366f1" /> : <ChevronDown size={15} color="#6366f1" />}
      </button>

      {open && (
        <div style={{ padding: '0 16px 16px' }}>
          <p style={{ fontSize: 12, color: '#4338ca', marginTop: 0, marginBottom: 10 }}>
            Column headers are matched case-insensitively. Use these names in your Excel file.
          </p>

          <div style={{ marginBottom: 10 }}>
            <p style={{ margin: '0 0 6px', fontSize: 12, fontWeight: 700, color: '#dc2626' }}>
              Required columns
            </p>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
              {REQUIRED.map(f => (
                <code key={f} style={{
                  fontSize: 11, padding: '2px 8px', borderRadius: 4,
                  background: '#fde8e8', color: '#9b1c1c', fontFamily: 'monospace'
                }}>{f}</code>
              ))}
            </div>
          </div>

          <div>
            <p style={{ margin: '0 0 6px', fontSize: 12, fontWeight: 700, color: '#6b7280' }}>
              Optional columns
            </p>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
              {OPTIONAL.map(f => (
                <code key={f} style={{
                  fontSize: 11, padding: '2px 8px', borderRadius: 4,
                  background: '#ede9fe', color: '#4c1d95', fontFamily: 'monospace'
                }}>{f}</code>
              ))}
            </div>
          </div>

          <div style={{
            marginTop: 12, padding: '10px 12px',
            background: '#fff7ed', borderRadius: 8,
            border: '1px solid #fed7aa'
          }}>
            <p style={{ margin: 0, fontSize: 11, color: '#9a3412', fontWeight: 600 }}>
              Word template placeholders
            </p>
            <p style={{ margin: '4px 0 0', fontSize: 11, color: '#7c2d12', fontFamily: 'monospace' }}>
              {'{{fullName}}  {{diagnosis}}  {{doctorName}}  {{visitDate}}  ...'}
            </p>
          </div>
        </div>
      )}
    </div>
  );
}
