import { useState } from 'react';
import { chatApi, errMsg } from '../api/api';

export default function PinCodeDialog({ chatId, onClose, onSuccess }) {
  const [pin, setPin]         = useState('');
  const [confirm, setConfirm] = useState('');
  const [error, setError]     = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setError('');

    if (pin.length < 4) {
      setError('Pin code must be at least 4 digits');
      return;
    }
    if (pin !== confirm) {
      setError('Pin codes do not match');
      return;
    }

    setLoading(true);
    try {
      await chatApi.setPin(chatId, pin);
      onSuccess?.();
      onClose();
    } catch (err) {
      setError('Server error: ' + errMsg(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <form className="modal" onClick={(e) => e.stopPropagation()} onSubmit={submit}>
        <h2>Set pin code</h2>
        <p className="muted small">
          The chat will be hidden until someone enters the pin code.
        </p>
        <input
          type="password"
          inputMode="numeric"
          maxLength={6}
          value={pin}
          onChange={(e) => setPin(e.target.value.replace(/\D/g, ''))}
          placeholder="Pin code (4-6 digits)"
          autoFocus
        />
        <input
          type="password"
          inputMode="numeric"
          maxLength={6}
          value={confirm}
          onChange={(e) => setConfirm(e.target.value.replace(/\D/g, ''))}
          placeholder="Repeat pin code"
        />
        {error && <div className="error">{error}</div>}
        <div className="modal-buttons">
          <button type="button" onClick={onClose}>Cancel</button>
          <button type="submit" disabled={loading}>
            {loading ? 'Saving...' : 'Save'}
          </button>
        </div>
      </form>
    </div>
  );
}
