import React, { useState } from 'react';

interface ChatMessage {
  id: string;
  sender: 'agent' | 'customer';
  text: string;
  ts: string;
}

export const CustomerChatView: React.FC = () => {
  const [messages, setMessages] = useState<ChatMessage[]>([
    {
      id: 'init-1',
      sender: 'agent',
      text: 'Namaste! Shipment DLV100001 ki delivery nahi ho paayi kyunki aap available nahi the. Please preferred date aur time slot (Morning / Afternoon / Evening) share karein. Opt out ke liye STOP reply karein.',
      ts: 'Just now',
    },
  ]);
  const [input, setInput] = useState('');
  const [optedOut, setOptedOut] = useState(false);

  const handleSend = () => {
    const trimmed = input.trim();
    if (!trimmed) return;
    const customerMsg: ChatMessage = {
      id: String(Date.now()),
      sender: 'customer',
      text: trimmed,
      ts: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
    };
    const next: ChatMessage[] = [...messages, customerMsg];

    if (/^\s*stop\s*$/i.test(trimmed)) {
      setOptedOut(true);
      next.push({
        id: String(Date.now() + 1),
        sender: 'agent',
        text: 'You have been opted out. We will not send any further messages regarding shipment DLV100001.',
        ts: 'Just now',
      });
    } else if (!optedOut) {
      next.push({
        id: String(Date.now() + 1),
        sender: 'agent',
        text: 'Received your message. Submitting your request for validation and TMS confirmation before final confirmation.',
        ts: 'Just now',
      });
    }
    setMessages(next);
    setInput('');
  };

  return (
    <div className="mx-auto flex h-[560px] max-w-md flex-col overflow-hidden rounded-2xl border border-slate-200 bg-[#efeae2] shadow-md">
      <div className="flex items-center justify-between bg-[#075e54] px-4 py-3 text-white">
        <div>
          <p className="text-sm font-semibold">DELIVERIQ Delivery Support</p>
          <p className="text-[11px] text-emerald-100">Shipment DLV100001 · Reply STOP to opt out</p>
        </div>
        <span className="rounded-full bg-emerald-500/30 px-2 py-0.5 text-[10px]">Encrypted</span>
      </div>

      <div className="flex-1 space-y-2 overflow-y-auto p-4">
        {messages.map((m) => (
          <div
            key={m.id}
            className={`max-w-[85%] rounded-lg px-3 py-2 text-sm shadow-sm ${
              m.sender === 'customer'
                ? 'ml-auto bg-[#d9fdd3] text-slate-900'
                : 'mr-auto bg-white text-slate-900'
            }`}
          >
            <p>{m.text}</p>
            <p className="mt-1 text-right text-[10px] text-slate-400">{m.ts}</p>
          </div>
        ))}
      </div>

      <div className="flex items-center gap-2 border-t border-slate-200 bg-[#f0f2f5] p-3">
        <input
          type="text"
          value={input}
          disabled={optedOut}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === 'Enter' && handleSend()}
          placeholder={optedOut ? 'Opted out — messaging paused' : 'Type a message (EN / HI / Hinglish / TA)...'}
          className="flex-1 rounded-full border border-slate-300 bg-white px-4 py-2 text-sm focus:outline-none"
        />
        <button
          onClick={handleSend}
          disabled={optedOut}
          className="rounded-full bg-[#075e54] px-4 py-2 text-sm font-medium text-white disabled:opacity-50"
        >
          Send
        </button>
      </div>
    </div>
  );
};
