import { useState } from 'react';
import { chatApi, errMsg } from '../api/api';

export default function PinVerifyDialog({ chatId, onSuccess, onCancel }) {
  const [pin, setPin]         = useState('');
  const [error, setError]     = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await chatApi.verifyPin(chatId, pin);
      if (res.valid) {
        onSuccess();
      } else {
        setError('Wrong pin code');
        setPin('');
      }
    } catch (err) {
      setError('Server error: ' + errMsg(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onCancel}>
      <form className="modal" onClick={(e) => e.stopPropagation()} onSubmit={submit}>
        <h2>🔒 Enter pin code</h2>
        <input
          type="password"
          inputMode="numeric"
          maxLength={6}
          value={pin}
          onChange={(e) => setPin(e.target.value.replace(/\D/g, ''))}
          placeholder="Pin code"
          autoFocus
        />
        {error && <div className="error">{error}</div>}
        <div className="modal-buttons">
          <button type="button" onClick={onCancel}>Cancel</button>
          <button type="submit" disabled={loading || pin.length < 4}>
            {loading ? 'Checking...' : 'Unlock'}
          </button>
        </div>
      </form>
    </div>
  );
}
