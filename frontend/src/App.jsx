import React, { useState, useCallback } from 'react';
import {
  FileSpreadsheet, FileText, FilePlus2,
  Zap, Eye, RotateCcw, ChevronRight,
  Stethoscope, AlertCircle
} from 'lucide-react';
import toast, { Toaster } from 'react-hot-toast';
import { DropZone } from './components/DropZone';
import { ResultsPanel } from './components/ResultsPanel';
import { SchemaPanel } from './components/SchemaPanel';
import { api } from './services/api';

const FONT = "'DM Sans', 'Segoe UI', system-ui, sans-serif";

export default function App() {
  const [excelFile, setExcelFile] = useState(null);
  const [templateFile, setTemplateFile] = useState(null);
  const [outputType, setOutputType] = useState('pdf');
  const [loading, setLoading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [result, setResult] = useState(null);
  const [backendOnline, setBackendOnline] = useState(null);

  React.useEffect(() => {
    fetch('http://localhost:8081/api/documents/health')
      .then(r => setBackendOnline(r.ok))
      .catch(() => setBackendOnline(false));
  }, []);

  const handleProcess = async () => {
    if (!excelFile) { toast.error('Please upload an Excel file.'); return; }

    setLoading(true);
    setProgress(10);
    setResult(null);

    try {
      const res = await api.process(excelFile, templateFile, outputType, p => setProgress(p));
      setProgress(100);
      setResult(res);
      if (res.success) toast.success(`Done! ${res.processedRecords} documents generated.`);
      else toast.error(res.message || 'Processing failed.');
    } catch (e) {
      toast.error(e.response?.data?.message || 'Server error. Is the backend running?');
    } finally {
      setLoading(false);
      setTimeout(() => setProgress(0), 800);
    }
  };

  const handlePreview = async () => {
    if (!excelFile) { toast.error('Upload an Excel file first.'); return; }
    setLoading(true);
    try {
      const blob = await api.preview(excelFile, templateFile, outputType);
      const url = URL.createObjectURL(blob);
      window.open(url, '_blank');
      toast.success('Preview opened in new tab.');
    } catch (e) {
      toast.error('Preview failed. Check your files and backend connection.');
    } finally {
      setLoading(false);
    }
  };

  const reset = () => {
    setExcelFile(null);
    setTemplateFile(null);
    setResult(null);
    setProgress(0);
  };

  return (
    <div style={{ fontFamily: FONT, minHeight: '100vh', background: '#f1f5f9' }}>
      <Toaster position="top-right" />

      <nav style={{
        background: '#0f172a',
        padding: '0 24px',
        display: 'flex', alignItems: 'center', justifyContent: 'space-between',
        height: 58, boxShadow: '0 1px 3px rgba(0,0,0,0.3)'
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <div style={{
            width: 32, height: 32, borderRadius: 8,
            background: 'linear-gradient(135deg, #3b82f6, #1d4ed8)',
            display: 'flex', alignItems: 'center', justifyContent: 'center'
          }}>
            <Stethoscope size={17} color="#fff" />
          </div>
          <span style={{ color: '#f8fafc', fontWeight: 700, fontSize: 15, letterSpacing: '-0.3px' }}>
            DocFill
          </span>
          <span style={{
            fontSize: 11, background: '#1e3a8a', color: '#93c5fd',
            padding: '2px 8px', borderRadius: 99, fontWeight: 500
          }}>Healthcare</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
          <div style={{
            width: 8, height: 8, borderRadius: '50%',
            background: backendOnline === null ? '#94a3b8' : backendOnline ? '#22c55e' : '#ef4444'
          }} />
          <span style={{ fontSize: 12, color: '#94a3b8' }}>
            {backendOnline === null ? 'Checking...' : backendOnline ? 'Backend connected' : 'Backend offline'}
          </span>
        </div>
      </nav>

      {backendOnline === false && (
        <div style={{
          background: '#fef2f2', borderBottom: '1px solid #fecaca',
          padding: '10px 24px', display: 'flex', gap: 8, alignItems: 'center'
        }}>
          <AlertCircle size={15} color="#dc2626" />
          <span style={{ fontSize: 13, color: '#991b1b' }}>
            Spring Boot backend is not running. Start it with{' '}
            <code style={{ background: '#fee2e2', padding: '1px 6px', borderRadius: 4 }}>
              mvn spring-boot:run
            </code>{' '}
            in the <code style={{ background: '#fee2e2', padding: '1px 6px', borderRadius: 4 }}>backend/</code> directory.
          </span>
        </div>
      )}

      <div style={{ maxWidth: 860, margin: '0 auto', padding: '32px 24px' }}>

        <div style={{ marginBottom: 28 }}>
          <h1 style={{ margin: 0, fontSize: 26, fontWeight: 800, color: '#0f172a', letterSpacing: '-0.5px' }}>
            Document Auto-Fill
          </h1>
          <p style={{ margin: '6px 0 0', color: '#64748b', fontSize: 14 }}>
            Upload patient data from Excel → generate filled Word or PDF documents in bulk.
          </p>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: 4, marginBottom: 28 }}>
          {['Upload Data', 'Choose Template', 'Select Output', 'Generate'].map((step, i) => (
            <React.Fragment key={step}>
              <div style={{
                display: 'flex', alignItems: 'center', gap: 6, padding: '5px 12px',
                borderRadius: 99, background: '#fff', border: '1px solid #e2e8f0',
                fontSize: 12, fontWeight: 500, color: '#475569'
              }}>
                <span style={{
                  width: 18, height: 18, borderRadius: '50%',
                  background: '#1a56db', color: '#fff',
                  display: 'inline-flex', alignItems: 'center', justifyContent: 'center',
                  fontSize: 10, fontWeight: 700
                }}>{i + 1}</span>
                {step}
              </div>
              {i < 3 && <ChevronRight size={13} color="#cbd5e1" />}
            </React.Fragment>
          ))}
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 }}>

          <div style={{
            background: '#fff', borderRadius: 14,
            border: '1px solid #e2e8f0', padding: '20px'
          }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 14 }}>
              <div style={{
                width: 32, height: 32, borderRadius: 8,
                background: '#ecfdf5', display: 'flex', alignItems: 'center', justifyContent: 'center'
              }}>
                <FileSpreadsheet size={16} color="#16a34a" />
              </div>
              <div>
                <p style={{ margin: 0, fontWeight: 700, fontSize: 13, color: '#0f172a' }}>Patient Data</p>
                <p style={{ margin: 0, fontSize: 11, color: '#94a3b8' }}>Excel file · required</p>
              </div>
            </div>
            <DropZone
              label="Drop Excel file here"
              accept={{ 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ['.xlsx'],
                        'application/vnd.ms-excel': ['.xls'] }}
              file={excelFile}
              onFile={setExcelFile}
              icon={FileSpreadsheet}
              hint=".xlsx or .xls"
              color="#16a34a"
            />
          </div>

          <div style={{
            background: '#fff', borderRadius: 14,
            border: '1px solid #e2e8f0', padding: '20px'
          }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 14 }}>
              <div style={{
                width: 32, height: 32, borderRadius: 8,
                background: '#eff6ff', display: 'flex', alignItems: 'center', justifyContent: 'center'
              }}>
                <FilePlus2 size={16} color="#1a56db" />
              </div>
              <div>
                <p style={{ margin: 0, fontWeight: 700, fontSize: 13, color: '#0f172a' }}>Document Template</p>
                <p style={{ margin: 0, fontSize: 11, color: '#94a3b8' }}>.docx or PDF AcroForm · optional</p>
              </div>
            </div>
            <DropZone
              label="Drop template here"
              accept={{
                'application/vnd.openxmlformats-officedocument.wordprocessingml.document': ['.docx'],
                'application/pdf': ['.pdf']
              }}
              file={templateFile}
              onFile={setTemplateFile}
              icon={FileText}
              hint="Skip to use default form"
              color="#1a56db"
            />
            {!templateFile && (
              <p style={{ fontSize: 11, color: '#94a3b8', marginTop: 10, marginBottom: 0, textAlign: 'center' }}>
                No template? A standard patient form will be generated automatically.
              </p>
            )}
          </div>
        </div>

        <div style={{
          background: '#fff', borderRadius: 14,
          border: '1px solid #e2e8f0', padding: '20px', marginTop: 16
        }}>
          <p style={{ margin: '0 0 12px', fontWeight: 700, fontSize: 13, color: '#0f172a' }}>
            Output Format
          </p>
          <div style={{ display: 'flex', gap: 10 }}>
            {[
              { value: 'pdf', label: 'PDF', desc: 'Print-ready, universally viewable', color: '#dc2626', bg: '#fef2f2' },
              { value: 'docx', label: 'Word (.docx)', desc: 'Editable, for further customization', color: '#1a56db', bg: '#eff6ff' }
            ].map(opt => (
              <label key={opt.value} style={{
                flex: 1, padding: '14px 16px', borderRadius: 10, cursor: 'pointer',
                border: `2px solid ${outputType === opt.value ? opt.color : '#e2e8f0'}`,
                background: outputType === opt.value ? opt.bg : '#fafafa',
                display: 'flex', alignItems: 'center', gap: 12, transition: 'all 0.15s'
              }}>
                <input
                  type="radio" name="outputType" value={opt.value}
                  checked={outputType === opt.value}
                  onChange={() => setOutputType(opt.value)}
                  style={{ display: 'none' }}
                />
                <div style={{
                  width: 18, height: 18, borderRadius: '50%',
                  border: `2px solid ${outputType === opt.value ? opt.color : '#d1d5db'}`,
                  background: outputType === opt.value ? opt.color : 'transparent',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                  flexShrink: 0
                }}>
                  {outputType === opt.value &&
                    <div style={{ width: 6, height: 6, borderRadius: '50%', background: '#fff' }} />}
                </div>
                <div>
                  <p style={{ margin: 0, fontWeight: 600, fontSize: 13, color: '#0f172a' }}>{opt.label}</p>
                  <p style={{ margin: 0, fontSize: 11, color: '#64748b' }}>{opt.desc}</p>
                </div>
              </label>
            ))}
          </div>
        </div>

        <SchemaPanel />

        {loading && progress > 0 && (
          <div style={{ marginTop: 20 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 6 }}>
              <span style={{ fontSize: 12, color: '#64748b' }}>Processing documents...</span>
              <span style={{ fontSize: 12, fontWeight: 600, color: '#1a56db' }}>{progress}%</span>
            </div>
            <div style={{ height: 6, background: '#e2e8f0', borderRadius: 99 }}>
              <div style={{
                height: '100%', borderRadius: 99, background: '#1a56db',
                width: `${progress}%`, transition: 'width 0.3s ease'
              }} />
            </div>
          </div>
        )}

        {!result && (
          <div style={{ display: 'flex', gap: 10, marginTop: 20 }}>
            <button
              onClick={handleProcess}
              disabled={loading || !excelFile}
              style={{
                flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8,
                padding: '13px 24px', borderRadius: 10, border: 'none',
                background: loading || !excelFile ? '#94a3b8' : '#1a56db',
                color: '#fff', fontWeight: 700, fontSize: 14,
                cursor: loading || !excelFile ? 'not-allowed' : 'pointer',
                transition: 'background 0.2s'
              }}
            >
              <Zap size={16} />
              {loading ? 'Processing...' : 'Generate Documents'}
            </button>

            <button
              onClick={handlePreview}
              disabled={loading || !excelFile}
              style={{
                display: 'flex', alignItems: 'center', gap: 8,
                padding: '13px 20px', borderRadius: 10,
                border: '1px solid #e2e8f0', background: '#fff',
                color: '#374151', fontWeight: 600, fontSize: 14,
                cursor: loading || !excelFile ? 'not-allowed' : 'pointer',
                opacity: loading || !excelFile ? 0.5 : 1
              }}
            >
              <Eye size={16} />
              Preview First Row
            </button>

            {(excelFile || templateFile) && (
              <button onClick={reset} style={{
                padding: '13px 14px', borderRadius: 10,
                border: '1px solid #e2e8f0', background: '#fff',
                color: '#64748b', cursor: 'pointer'
              }}>
                <RotateCcw size={16} />
              </button>
            )}
          </div>
        )}

        <ResultsPanel result={result} onReset={reset} />
      </div>
    </div>
  );
}
