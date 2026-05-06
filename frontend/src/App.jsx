import { useState, useEffect } from 'react';
import Login from './components/Login';
import ChatList from './components/ChatList';
import ChatWindow from './components/ChatWindow';

export default function App() {
  const [user, setUser] = useState(null);
  const [activeChatId, setActiveChatId] = useState(null);

  // Restore session
  useEffect(() => {
    const raw = localStorage.getItem('user');
    if (raw) {
      try { setUser(JSON.parse(raw)); } catch {}
    }
  }, []);

  const handleLogin = (u) => {
    localStorage.setItem('user', JSON.stringify(u));
    setUser(u);
  };

  const handleLogout = () => {
    localStorage.removeItem('user');
    setUser(null);
    setActiveChatId(null);
  };

  if (!user) {
    return <Login onLogin={handleLogin} />;
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="sidebar-header">
          <div>
            <div className="muted">Logged in as</div>
            <div className="username">{user.username}</div>
          </div>
          <button className="btn-text" onClick={handleLogout}>Logout</button>
        </div>
        <ChatList
          user={user}
          activeChatId={activeChatId}
          onSelectChat={setActiveChatId}
        />
      </aside>
      <main className="main">
        {activeChatId ? (
          <ChatWindow
            key={activeChatId}
            chatId={activeChatId}
            user={user}
          />
        ) : (
          <div className="empty-state">
            <div>Select a chat or create a new one</div>
          </div>
        )}
      </main>
    </div>
  );
}
