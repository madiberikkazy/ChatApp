import { useState, useEffect } from 'react';
import { chatApi, userApi, errMsg } from '../api/api';

export default function ChatList({ user, activeChatId, onSelectChat }) {
  const [chats, setChats]       = useState([]);
  const [loading, setLoading]   = useState(false);
  const [showCreate, setShowCreate] = useState(false);
  const [newName, setNewName]   = useState('');
  const [allUsers, setAllUsers] = useState([]);
  const [picked, setPicked]     = useState([]);

  const loadChats = async () => {
    setLoading(true);
    try {
      const list = await chatApi.getUserChats(user.id);
      setChats(list);
    } catch (err) {
      alert(errMsg(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadChats(); }, [user.id]);

  const openCreate = async () => {
    setShowCreate(true);
    setNewName('');
    setPicked([]);
    try {
      const all = await userApi.listAll();
      setAllUsers(all.filter(u => u.id !== user.id));
    } catch (err) {
      alert(errMsg(err));
    }
  };

  const togglePick = (id) =>
    setPicked(p => p.includes(id) ? p.filter(x => x !== id) : [...p, id]);

  const submitCreate = async (e) => {
    e.preventDefault();
    try {
      await chatApi.create(newName, user.id, picked);
      setShowCreate(false);
      await loadChats();
    } catch (err) {
      alert(errMsg(err));
    }
  };

  return (
    <div className="chat-list">
      <div className="chat-list-header">
        <h2>Chats</h2>
        <button onClick={openCreate}>+ New</button>
      </div>

      {loading && <div className="muted">Loading...</div>}

      {!loading && chats.length === 0 && (
        <div className="muted small">No chats yet. Create one.</div>
      )}

      {chats.map(c => (
        <div
          key={c.id}
          className={'chat-item' + (c.id === activeChatId ? ' active' : '')}
          onClick={() => onSelectChat(c.id)}
        >
          <div className="chat-item-name">
            {c.name} {c.hasPin && <span className="lock">🔒</span>}
          </div>
          <div className="chat-item-members">
            {c.members.map(m => m.username).join(', ')}
          </div>
        </div>
      ))}

      {showCreate && (
        <div className="modal-overlay" onClick={() => setShowCreate(false)}>
          <form className="modal" onClick={(e) => e.stopPropagation()} onSubmit={submitCreate}>
            <h2>New chat</h2>
            <input
              type="text"
              placeholder="Chat name"
              value={newName}
              onChange={(e) => setNewName(e.target.value)}
              required
              autoFocus
            />

            <div className="user-pick-label">Add members:</div>
            <div className="user-pick-list">
              {allUsers.length === 0 && <div className="muted small">No other users yet</div>}
              {allUsers.map(u => (
                <label key={u.id} className="user-pick">
                  <input
                    type="checkbox"
                    checked={picked.includes(u.id)}
                    onChange={() => togglePick(u.id)}
                  />
                  {u.username}
                </label>
              ))}
            </div>

            <div className="modal-buttons">
              <button type="button" onClick={() => setShowCreate(false)}>Cancel</button>
              <button type="submit">Create</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
