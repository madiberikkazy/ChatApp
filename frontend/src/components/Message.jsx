import { chatApi } from '../api/api';

export default function Message({ message, currentUserId }) {
  const isOwn = message.senderId === currentUserId;
  const photoUrl = chatApi.getPhotoUrl(message.id);

  const time = new Date(message.createdAt).toLocaleTimeString([], {
    hour: '2-digit', minute: '2-digit'
  });

  return (
    <div className={'message ' + (isOwn ? 'own' : 'other')}>
      <div className="bubble">
        {!isOwn && <div className="sender">{message.senderName}</div>}

        {message.hasPhoto && (
          <img
            src={photoUrl}
            alt=""
            className="message-photo"
            onClick={() => window.open(photoUrl, '_blank')}
          />
        )}

        {message.content && (
          <div className="text">{message.content}</div>
        )}

        <div className="time">{time}</div>
      </div>
    </div>
  );
}
