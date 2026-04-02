import React, { useState, useRef, useEffect } from 'react';

const App: React.FC = () => {
  const [log, setLog] = useState<string>('');
  const [isConnected, setIsConnected] = useState<boolean>(false);
  const canvasRef = useRef<HTMLCanvasElement>(null);

  const addLog = (message: string) => {
    setLog(prev => prev + '\n• ' + message);
  };

  const connectToStream = async () => {
    const ip = prompt("Enter your phone's LAN IP (e.g. 192.168.1.45):", "192.168.1.45");
    if (!ip) return;

    const url = `http://${ip}:8080`;

    addLog(`Connecting to raw socket stream: ${url}`);

    try {
      const response = await fetch(url, { method: 'GET' });

      if (!response.ok || !response.body) {
        addLog('Failed to connect');
        return;
      }

      setIsConnected(true);

      const reader = response.body.getReader();
      let buffer = new Uint8Array(0);

      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        // Append new data
        const newBuffer = new Uint8Array(buffer.length + value.length);
        newBuffer.set(buffer);
        newBuffer.set(value, buffer.length);
        buffer = newBuffer;

        // Parse length-prefixed JPEG
        while (buffer.length >= 4) {
          const length = (buffer[0] << 24) | (buffer[1] << 16) | (buffer[2] << 8) | buffer[3];

          if (buffer.length >= 4 + length) {
            const jpegBytes = buffer.slice(4, 4 + length);

            // Manual byte-to-image
            const blob = new Blob([jpegBytes], { type: 'image/jpeg' });
            const imageUrl = URL.createObjectURL(blob);

            const canvas = canvasRef.current;
            if (canvas) {
              const ctx = canvas.getContext('2d');
              const img = new Image();
              img.onload = () => {
                canvas.width = img.width;
                canvas.height = img.height;
                ctx?.drawImage(img, 0, 0);
                URL.revokeObjectURL(imageUrl);
              };
              img.src = imageUrl;
            }

            addLog(`Received & decoded frame: ${jpegBytes.length} bytes`);

            // Remove processed data
            buffer = buffer.slice(4 + length);
          } else {
            break; // wait for more data
          }
        }
      }
    } catch (err) {
      addLog('Connection error: ' + (err as Error).message);
    }
  };

  return (
    <div style={{ padding: '20px', fontFamily: 'Arial, sans-serif', textAlign: 'center', maxWidth: '900px', margin: '0 auto' }}>
      <h1>Live Stream Viewer (Manual Socket Byte Handling)</h1>

      <button
        onClick={connectToStream}
        disabled={isConnected}
        style={{
          padding: '15px 40px',
          fontSize: '18px',
          backgroundColor: isConnected ? '#888' : '#4CAF50',
          color: 'white',
          border: 'none',
          borderRadius: '8px',
          cursor: isConnected ? 'default' : 'pointer',
          margin: '30px auto',
          display: 'block'
        }}
      >
        {isConnected ? '✅ Connected - Receiving Raw Bytes' : '🔴 Connect & Handle Bytes Manually'}
      </button>

      <canvas
        ref={canvasRef}
        style={{
          width: '100%',
          maxWidth: '800px',
          border: '4px solid #333',
          borderRadius: '12px',
          backgroundColor: '#000',
          display: isConnected ? 'block' : 'none'
        }}
      />

      <div style={{ marginTop: '40px', textAlign: 'left' }}>
        <h3>Log (Raw Byte Flow)</h3>
        <pre style={{ 
          backgroundColor: '#f5f5f5', 
          padding: '15px', 
          borderRadius: '8px',
          whiteSpace: 'pre-wrap',
          maxHeight: '400px',
          overflowY: 'auto',
          fontSize: '14px'
        }}>
          {log || 'Click Connect to start receiving raw bytes...'}
        </pre>
      </div>
    </div>
  );
};

export default App;