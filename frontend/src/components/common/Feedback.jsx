import { AlertCircle, CheckCircle2, Info, LoaderCircle } from 'lucide-react';

export function Loading({ label = 'Loading data' }) {
  return <div className="loading-state"><LoaderCircle className="spin" size={23} /><span>{label}</span></div>;
}

export function EmptyState({ title = 'No records found', description = 'Try adjusting your search or add a new record.' }) {
  return <div className="empty-state"><div className="empty-icon"><Info size={21} /></div><h3>{title}</h3><p>{description}</p></div>;
}

export function InlineError({ message, onRetry }) {
  return <div className="inline-error"><AlertCircle size={18} /><span>{message}</span>{onRetry && <button className="text-button" onClick={onRetry}>Try again</button>}</div>;
}

export function ToastViewport({ toast, onDismiss }) {
  if (!toast) return null;
  const Icon = toast.type === 'error' ? AlertCircle : CheckCircle2;
  return <div className={`toast-message ${toast.type}`} role="status" onClick={onDismiss}><Icon size={18} />{toast.message}<button aria-label="Dismiss" onClick={onDismiss}>×</button></div>;
}

export function Modal({ title, subtitle, children, onClose, size = '' }) {
  return <div className="modal-backdrop-custom" role="presentation" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
    <section className={`modal-card ${size}`} role="dialog" aria-modal="true" aria-label={title}>
      <header className="modal-header"><div><h2>{title}</h2>{subtitle && <p>{subtitle}</p>}</div><button className="icon-button" aria-label="Close" onClick={onClose}>×</button></header>
      {children}
    </section>
  </div>;
}

export function ConfirmDialog({ title, message, busy, onCancel, onConfirm }) {
  return <Modal title={title} subtitle={message} onClose={onCancel}>
    <div className="modal-actions"><button className="btn btn-light" disabled={busy} onClick={onCancel}>Cancel</button>
      <button className="btn btn-danger" disabled={busy} onClick={onConfirm}>{busy ? 'Deleting…' : 'Delete'}</button></div>
  </Modal>;
}
