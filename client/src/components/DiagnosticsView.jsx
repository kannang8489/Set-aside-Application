import { useState, useCallback } from 'react';
import { Button } from './atoms/index.js';
import { authHeader } from '../services/authService.js';

const API_URL = import.meta.env.VITE_API_URL || '';

/**
 * DiagnosticsView — system health checks panel.
 */
export default function DiagnosticsView() {
  const [serverStatus, setServerStatus] = useState(null);
  const [dbStatus,     setDbStatus]     = useState(null);
  const [loading,      setLoading]      = useState(false);

  const testServer = useCallback(async () => {
    setLoading(true);
    try {
      const r    = await fetch(`${API_URL}/actuator/health`, { headers: authHeader() });
      const data = await r.json();
      setServerStatus({ ok: r.ok, value: `${data.status}` });
    } catch (e) {
      setServerStatus({ ok: false, value: e.message });
    } finally { setLoading(false); }
  }, []);

  const testDatabase = useCallback(async () => {
    setLoading(true);
    try {
      const r    = await fetch(`${API_URL}/actuator/health/db`, { headers: authHeader() });
      const data = await r.json();
      setDbStatus({ ok: r.ok, value: `${data.status}` });
    } catch (e) {
      setDbStatus({ ok: false, value: e.message });
    } finally { setLoading(false); }
  }, []);

  const StatusPill = ({ status }) => {
    if (!status) return null;
    return (
      <span style={{
        display: 'inline-flex', alignItems: 'center', gap: '6px',
        padding: '4px 12px', borderRadius: 'var(--radius-full)',
        fontSize: 'var(--font-size-sm)', fontWeight: 'var(--font-weight-semibold)',
        background: status.ok ? 'var(--color-success-subtle)' : 'var(--color-danger-subtle)',
        color: status.ok ? 'var(--color-success)' : 'var(--color-danger)',
      }}>
        {status.ok ? '✓' : '✕'} {status.value}
      </span>
    );
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-xl)' }}>
      <div className="panel">
        <div className="panel__header">
          <div>
            <div className="panel__title">System Health</div>
            <div className="panel__subtitle">Check connectivity to the API and database</div>
          </div>
        </div>
        <div className="panel__body">
          <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-lg)' }}>

            {/* API */}
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between',
              padding: 'var(--space-md) var(--space-lg)', borderRadius: 'var(--radius-md)',
              background: 'var(--color-bg-elevated)', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-md)' }}>
                <span style={{ fontSize: '1.5rem' }}>🌐</span>
                <div>
                  <div style={{ fontWeight: 'var(--font-weight-semibold)', color: 'var(--color-text-primary)' }}>
                    API Server
                  </div>
                  <div style={{ fontSize: 'var(--font-size-xs)', color: 'var(--color-text-muted)' }}>
                    Spring Boot · /actuator/health
                  </div>
                </div>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-md)' }}>
                <StatusPill status={serverStatus} />
                <Button size="sm" onClick={testServer} disabled={loading}>Test</Button>
              </div>
            </div>

            {/* DB */}
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between',
              padding: 'var(--space-md) var(--space-lg)', borderRadius: 'var(--radius-md)',
              background: 'var(--color-bg-elevated)', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-md)' }}>
                <span style={{ fontSize: '1.5rem' }}>🗄️</span>
                <div>
                  <div style={{ fontWeight: 'var(--font-weight-semibold)', color: 'var(--color-text-primary)' }}>
                    PostgreSQL Database
                  </div>
                  <div style={{ fontSize: 'var(--font-size-xs)', color: 'var(--color-text-muted)' }}>
                    Port 5435 · /actuator/health/db
                  </div>
                </div>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-md)' }}>
                <StatusPill status={dbStatus} />
                <Button size="sm" variant="secondary" onClick={testDatabase} disabled={loading}>Test</Button>
              </div>
            </div>

          </div>
        </div>
      </div>
    </div>
  );
}
