import { useState, useRef } from 'react';
import { chatApi, errMsg } from '../api/api';

export default function MessageInput({ chatId, senderId, onMessageSent }) {
  const [text, setText]       = useState('');
  const [photoFile, setPhoto] = useState(null);
  const [preview, setPreview] = useState(null);
  const [sending, setSending] = useState(false);
  const fileRef = useRef(null);

  const handlePhotoChange = (e) => {
    const file = e.target.files[0];
    if (!file) return;

    if (!file.type.startsWith('image/')) {
      alert('Only image files are allowed');
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      alert('Image must be smaller than 5MB');
      return;
    }
    setPhoto(file);
    const r = new FileReader();
    r.onloadend = () => setPreview(r.result);
    r.readAsDataURL(file);
  };

  const removePhoto = () => {
    setPhoto(null);
    setPreview(null);
    if (fileRef.current) fileRef.current.value = '';
  };

  const send = async () => {
    if (!text.trim() && !photoFile) return;
    setSending(true);
    try {
      const msg = await chatApi.sendMessage(chatId, senderId, text, photoFile);
      onMessageSent(msg);
      setText('');
      removePhoto();
    } catch (err) {
      alert('Send failed: ' + errMsg(err));
    } finally {
      setSending(false);
    }
  };

  return (
    <div className="message-input">
      {preview && (
        <div className="photo-preview">
          <img src={preview} alt="" />
          <button type="button" onClick={removePhoto} title="Remove">×</button>
        </div>
      )}

      <div className="input-row">
        <button
          type="button"
          className="icon-btn"
          onClick={() => fileRef.current.click()}
          disabled={sending}
          title="Attach photo"
        >📷</button>

        <input
          ref={fileRef}
          type="file"
          accept="image/*"
          style={{ display: 'none' }}
          onChange={handlePhotoChange}
        />

        <input
          type="text"
          value={text}
          onChange={(e) => setText(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
              e.preventDefault();
              send();
            }
          }}
          placeholder="Type a message..."
          disabled={sending}
        />

        <button
          onClick={send}
          disabled={sending || (!text.trim() && !photoFile)}
        >
          {sending ? '...' : 'Send'}
        </button>
      </div>
    </div>
  );
}
