import { useState, useEffect, useRef } from 'react';
import { chatApi, errMsg } from '../api/api';
import Message from './Message';
import MessageInput from './MessageInput';
import PinCodeDialog from './PinCodeDialog';
import PinVerifyDialog from './PinVerifyDialog';

export default function ChatWindow({ chatId, user }) {
  const [chat, setChat]         = useState(null);
  const [messages, setMessages] = useState([]);
  const [loading, setLoading]   = useState(true);
  const [unlocked, setUnlocked] = useState(false);
  const [showPinDialog, setShowPinDialog]       = useState(false);
  const [showPinVerify, setShowPinVerify]       = useState(false);
  const messagesEndRef = useRef(null);

  // Load chat info
  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const c = await chatApi.getChat(chatId);
        setChat(c);
        // If pinned, show verify dialog and don't load messages yet
        if (c.hasPin) {
          setUnlocked(false);
          setShowPinVerify(true);
        } else {
          setUnlocked(true);
        }
      } catch (err) {
        alert(errMsg(err));
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [chatId]);

  // Load messages when unlocked
  const loadMessages = async () => {
    try {
      const list = await chatApi.getMessages(chatId);
      setMessages(list);
    } catch (err) {
      alert(errMsg(err));
    }
  };

  useEffect(() => {
    if (unlocked) loadMessages();
  }, [unlocked, chatId]);

  // Scroll to bottom on new messages
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  // Refresh chat (e.g. to update hasPin status)
  const refreshChat = async () => {
    const c = await chatApi.getChat(chatId);
    setChat(c);
  };

  const handleSent = (newMsg) => {
    setMessages(prev => [...prev, newMsg]);
  };

  const handleRemovePin = async () => {
    if (!confirm('Remove pin code from this chat?')) return;
    try {
      await chatApi.removePin(chatId);
      await refreshChat();
    } catch (err) {
      alert(errMsg(err));
    }
  };

  if (loading) {
    return <div className="empty-state">Loading...</div>;
  }

  if (!chat) {
    return <div className="empty-state">Chat not found</div>;
  }

  // Locked: show only the verify dialog
  if (chat.hasPin && !unlocked) {
    return (
      <>
        <div className="empty-state">🔒 This chat is protected by a pin code</div>
        {showPinVerify && (
          <PinVerifyDialog
            chatId={chatId}
            onSuccess={() => { setUnlocked(true); setShowPinVerify(false); }}
            onCancel={() => setShowPinVerify(false)}
          />
        )}
        {!showPinVerify && (
          <div className="empty-state">
            <button onClick={() => setShowPinVerify(true)}>Enter pin code</button>
          </div>
        )}
      </>
    );
  }

  return (
    <div className="chat-window">
      <header className="chat-window-header">
        <div>
          <h2>{chat.name}</h2>
          <div className="muted small">
            {chat.members.map(m => m.username).join(', ')}
          </div>
        </div>
        <div className="chat-actions">
          {chat.hasPin ? (
            <button onClick={handleRemovePin}>🔓 Remove pin</button>
          ) : (
            <button onClick={() => setShowPinDialog(true)}>🔒 Set pin code</button>
          )}
        </div>
      </header>

      <div className="messages">
        {messages.length === 0 && (
          <div className="muted small center">No messages yet. Say hi!</div>
        )}
        {messages.map(m => (
          <Message key={m.id} message={m} currentUserId={user.id} />
        ))}
        <div ref={messagesEndRef} />
      </div>

      <MessageInput
        chatId={chatId}
        senderId={user.id}
        onMessageSent={handleSent}
      />

      {showPinDialog && (
        <PinCodeDialog
          chatId={chatId}
          onClose={() => setShowPinDialog(false)}
          onSuccess={refreshChat}
        />
      )}
    </div>
  );
}
