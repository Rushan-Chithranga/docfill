import React, { useCallback } from 'react';
import { useDropzone } from 'react-dropzone';

export function DropZone({ label, accept, file, onFile, icon: Icon, hint, color = '#1a56db' }) {
  const onDrop = useCallback(accepted => { if (accepted[0]) onFile(accepted[0]); }, [onFile]);
  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept,
    maxFiles: 1
  });

  return (
    <div
      {...getRootProps()}
      style={{
        border: `2px dashed ${file ? color : isDragActive ? color : '#d1d5db'}`,
        borderRadius: '12px',
        padding: '28px 20px',
        textAlign: 'center',
        cursor: 'pointer',
        background: file ? `${color}08` : isDragActive ? `${color}10` : '#fafafa',
        transition: 'all 0.2s ease'
      }}
    >
      <input {...getInputProps()} />
      <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '10px' }}>
        <div style={{
          width: 48, height: 48, borderRadius: '50%',
          background: file ? `${color}18` : '#f3f4f6',
          display: 'flex', alignItems: 'center', justifyContent: 'center'
        }}>
          {Icon && <Icon size={22} color={file ? color : '#6b7280'} />}
        </div>
        {file ? (
          <>
            <p style={{ margin: 0, fontWeight: 600, color: color, fontSize: 14 }}>{file.name}</p>
            <p style={{ margin: 0, fontSize: 12, color: '#6b7280' }}>
              {(file.size / 1024).toFixed(1)} KB · click to replace
            </p>
          </>
        ) : (
          <>
            <p style={{ margin: 0, fontWeight: 600, color: '#374151', fontSize: 14 }}>{label}</p>
            <p style={{ margin: 0, fontSize: 12, color: '#9ca3af' }}>{hint}</p>
          </>
        )}
      </div>
    </div>
  );
}
