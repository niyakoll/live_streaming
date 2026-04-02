import React, { useState } from 'react';

const App: React.FC = () => {
  const [streamUrl, setStreamUrl] = useState<string>('');
  const [log, setLog] = useState<string>('');

  const connectToStream = () => {
    const ip = prompt("Enter your phone's LAN IP (e.g. 192.168.1.45):", "192.168.1.45");
    if (ip) {
      const url = `http://${ip}:8080`;
      setStreamUrl(url);
      addLog(`Connecting to live stream from ${url}`);
    }
  };

  const addLog = (message: string) => {
    setLog(prev => prev + '\n• ' + message);
  };

  return (
    <div style={{ padding: '20px', fontFamily: 'Arial, sans-serif', textAlign: 'center', maxWidth: '800px', margin: '0 auto' }}>
      <h1>Live Stream Viewer (React Client)</h1>
      
      <button
        onClick={connectToStream}
        style={{
          padding: '15px 40px',
          fontSize: '18px',
          backgroundColor: '#4CAF50',
          color: 'white',
          border: 'none',
          borderRadius: '8px',
          cursor: 'pointer',
          margin: '30px auto',
          display: 'block'
        }}
      >
        🔴 Connect to Live Stream
      </button>

      {streamUrl && (
        <div>
          <img
            src={streamUrl}
            alt="Live Stream from your phone"
            style={{
              width: '100%',
              height:'100%',
              maxHeight:'800px',
              maxWidth: '800px',
              border: '4px solid #333',
              borderRadius: '12px',
              backgroundColor: '#000'
            }}
          />
          <p style={{ marginTop: '15px', color: '#666', fontSize: '16px' }}>
            Watching live from your Android phone 🎥
          </p>
        </div>
      )}

      <div style={{ marginTop: '40px', textAlign: 'left' }}>
        <h3>Log</h3>
        <pre style={{ 
          backgroundColor: '#f5f5f5', 
          padding: '15px', 
          borderRadius: '8px',
          whiteSpace: 'pre-wrap',
          maxHeight: '300px',
          overflowY: 'auto',
          fontSize: '14px'
        }}>
          {log || 'Click the button and enter your phone IP...'}
        </pre>
      </div>
    </div>
  );
};

export default App;