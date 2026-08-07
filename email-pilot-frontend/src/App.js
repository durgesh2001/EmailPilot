import React, { useState, useEffect } from 'react';
import { Mail, Clock, CheckCircle, User, Send, RefreshCw } from 'lucide-react';

function App() {
  const [tickets, setTickets] = useState([]);
  const [metrics, setMetrics] = useState({ pending: 0, resolved: 0, totalReceived24h: 0 });
  const [selectedTicket, setSelectedTicket] = useState(null);
  const [liveResponseBuffer, setLiveResponseBuffer] = useState("");
  const [isSyncing, setIsSyncing] = useState(false);

  const REST_API_BASE_URL = "http://localhost:8080/api/tickets";

  const refreshSystemDashboardData = async () => {
    setIsSyncing(true);
    try {
      const networkStatsFetch = await fetch(`${REST_API_BASE_URL}/stats`);
      const convertedStatsJson = await networkStatsFetch.json();
      setMetrics(convertedStatsJson);

      const networkQueueFetch = await fetch(`${REST_API_BASE_URL}/queue`);
      const convertedQueueJson = await networkQueueFetch.json();
      setTickets(convertedQueueJson);

      if (convertedQueueJson.length > 0 && !selectedTicket) {
        setSelectedTicket(convertedQueueJson[0]);
        setLiveResponseBuffer(convertedQueueJson[0].aiGeneratedDraft || "");
      }
    } catch (err) {
      console.error("Failed processing synchronization update operations: ", err);
    } finally {
      setIsSyncing(false);
    }
  };

  useEffect(() => {
    refreshSystemDashboardData();
  }, []);

  const changeSelectedWorkspaceTicket = (ticketObject) => {
    setSelectedTicket(ticketObject);
    setLiveResponseBuffer(ticketObject.aiGeneratedDraft || "");
  };

  const handleTransmitResolutionAction = async () => {
    if (!selectedTicket) return;
    try {
      await fetch(`${REST_API_BASE_URL}/${selectedTicket.id}/resolve`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ finalReply: liveResponseBuffer })
      });
      alert("Resolution processing verified. Reply transmission simulation executed successfully!");
      setSelectedTicket(null);
      refreshSystemDashboardData();
    } catch (err) {
      console.error("Resolution transaction failure details: ", err);
    }
  };

  return (
    <div style={{ fontFamily: 'Segoe UI, system-ui, sans-serif', backgroundColor: '#0b0f19', color: '#f8fafc', minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>

      {/* Upper Navigation Header System Layout */}
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '16px 32px', backgroundColor: '#111827', borderBottom: '1px solid #1f2937' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
          <div style={{ backgroundColor: '#059669', color: '#ffffff', padding: '6px 12px', borderRadius: '8px', fontWeight: 'bold', fontSize: '14px' }}>AI</div>
          <h1 style={{ margin: 0, fontSize: '18px', fontWeight: 600, letterSpacing: '-0.025em' }}>Communication Assistant Dashboard</h1>
        </div>
        <button onClick={refreshSystemDashboardData} style={{ display: 'flex', alignItems: 'center', gap: '8px', backgroundColor: '#1f2937', border: '1px solid #374151', color: '#f3f4f6', padding: '8px 16px', borderRadius: '6px', cursor: 'pointer', fontWeight: 500, fontSize: '13px' }}>
          <RefreshCw size={14} style={{ transform: isSyncing ? 'rotate(360deg)' : 'none', transition: 'transform 1s ease' }} /> Refresh Workspace
        </button>
      </header>

      {/* Trailing High-Density Multi-Metric Cards View Node */}
      <section style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '24px', padding: '24px 32px' }}>
        <div style={{ backgroundColor: '#111827', padding: '20px', borderRadius: '12px', border: '1px solid #1f2937', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <p style={{ margin: 0, fontSize: '11px', color: '#9ca3af', textTransform: 'uppercase', fontWeight: 600, letterSpacing: '0.05em' }}>Total Ingested (24h)</p>
            <h3 style={{ margin: '6px 0 0 0', fontSize: '28px', fontWeight: 700 }}>{metrics.totalReceived24h}</h3>
          </div>
          <Mail size={28} color="#3b82f6" style={{ backgroundColor: '#2563eb15', padding: '10px', borderRadius: '10px' }} />
        </div>
        <div style={{ backgroundColor: '#111827', padding: '20px', borderRadius: '12px', border: '1px solid #1f2937', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <p style={{ margin: 0, fontSize: '11px', color: '#9ca3af', textTransform: 'uppercase', fontWeight: 600, letterSpacing: '0.05em' }}>Urgent Priority Queue Backlog</p>
            <h3 style={{ margin: '6px 0 0 0', fontSize: '28px', fontWeight: 700, color: '#ef4444' }}>{metrics.pending}</h3>
          </div>
          <Clock size={28} color="#ef4444" style={{ backgroundColor: '#dc262615', padding: '10px', borderRadius: '10px' }} />
        </div>
        <div style={{ backgroundColor: '#111827', padding: '20px', borderRadius: '12px', border: '1px solid #1f2937', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <p style={{ margin: 0, fontSize: '11px', color: '#9ca3af', textTransform: 'uppercase', fontWeight: 600, letterSpacing: '0.05em' }}>Total AI Resolutions Dispatched</p>
            <h3 style={{ margin: '6px 0 0 0', fontSize: '28px', fontWeight: 700, color: '#10b981' }}>{metrics.resolved}</h3>
          </div>
          <CheckCircle size={28} color="#10b981" style={{ backgroundColor: '#05966915', padding: '10px', borderRadius: '10px' }} />
        </div>
      </section>

      {/* Main Execution Split-Pane Core Assembly Container */}
      <main style={{ flex: 1, display: 'flex', padding: '0 32px 32px 32px', gap: '24px', overflow: 'hidden' }}>

        {/* Left Interactive Queue Summary List Component Container */}
        <div style={{ width: '35%', backgroundColor: '#111827', borderRadius: '12px', border: '1px solid #1f2937', display: 'flex', flexDirection: 'column', overflowY: 'auto' }}>
          <div style={{ padding: '16px', borderBottom: '1px solid #1f2937', fontWeight: 600, fontSize: '12px', color: '#9ca3af', letterSpacing: '0.05em' }}>
            PRIORITIZED EMAIL PIPELINE (URGENT HIGHEST)
          </div>
          {tickets.length === 0 ? (
            <p style={{ padding: '24px', color: '#4b5563', textAlign: 'center', fontSize: '13px' }}>Operational sync active. Pipeline empty.</p>
          ) : (
            tickets.map((ticketItem) => (
              <div
                key={ticketItem.id}
                onClick={() => changeSelectedWorkspaceTicket(ticketItem)}
                style={{ padding: '16px', borderBottom: '1px solid #1f2937', cursor: 'pointer', backgroundColor: selectedTicket?.id === ticketItem.id ? '#1f2937' : 'transparent', transition: 'background-color 0.2s ease' }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <span style={{ fontSize: '10px', padding: '2px 8px', borderRadius: '9999px', fontWeight: 700, backgroundColor: ticketItem.priorityTier === 'URGENT' ? '#ef444415' : '#374151', color: ticketItem.priorityTier === 'URGENT' ? '#f87171' : '#9ca3af', border: ticketItem.priorityTier === 'URGENT' ? '1px solid #ef444430' : 'none' }}>
                    {ticketItem.priorityTier}
                  </span>
                  <span style={{ fontSize: '11px', color: '#6b7280', fontWeight: 500, textAlign: 'right' }}>
                    {new Date(ticketItem.receivedAt).toLocaleDateString()} {new Date(ticketItem.receivedAt).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})}
                  </span>
                </div>
                <h4 style={{ margin: '10px 0 4px 0', fontSize: '13px', fontWeight: 600, color: '#f1f5f9', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{ticketItem.subject}</h4>
                <p style={{ margin: 0, fontSize: '12px', color: '#94a3b8', display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden', lineHeight: '1.5' }}>{ticketItem.bodyContent}</p>
              </div>
            ))
          )}
        </div>

        {/* Right Active Dynamic Focus Core Inference Board Workspace */}
        <div style={{ width: '65%', display: 'flex', flexDirection: 'column', gap: '24px' }}>
          {selectedTicket ? (
            <>
              {/* Box Structural Metadata Block Row */}
              <div style={{ backgroundColor: '#111827', padding: '24px', borderRadius: '12px', border: '1px solid #1f2937' }}>
                <h3 style={{ margin: '0 0 6px 0', fontSize: '16px', fontWeight: 600, color: '#ffffff' }}>{selectedTicket.subject}</h3>
                <p style={{ margin: '0 0 16px 0', fontSize: '12px', color: '#10b981', fontWeight: 500 }}>From: <span style={{ fontFamily: 'monospace' }}>{selectedTicket.senderAddress}</span></p>
                <div style={{ backgroundColor: '#0b0f19', padding: '16px', borderRadius: '8px', fontSize: '13px', lineHeight: '1.6', color: '#cbd5e1', border: '1px solid #1f2937' }}>
                  {selectedTicket.bodyContent}
                </div>

                {/* Cognitive Extraction Summary Entity Blocks */}
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '16px', marginTop: '16px', fontSize: '11px', backgroundColor: '#1f293740', padding: '12px', borderRadius: '8px', border: '1px solid #1f2937' }}>
                  <div><strong style={{ color: '#9ca3af' }}>Extracted Phone:</strong> <span style={{ color: '#e2e8f0', fontFamily: 'monospace' }}>{selectedTicket.extractedPhone}</span></div>
                  <div><strong style={{ color: '#9ca3af' }}>Backup Contact Email:</strong> <span style={{ color: '#e2e8f0', fontFamily: 'monospace' }}>{selectedTicket.extractedAltEmail}</span></div>
                  <div><strong style={{ color: '#9ca3af' }}>Sentiment Evaluation:</strong> <span style={{ color: selectedTicket.sentimentStatus === 'NEGATIVE' ? '#f87171' : '#34d399', fontWeight: 700 }}>{selectedTicket.sentimentStatus}</span></div>
                </div>
              </div>

              {/* Editable Grounded Response Node Panel */}
              <div style={{ backgroundColor: '#111827', padding: '24px', borderRadius: '12px', border: '1px solid #1f2937', flex: 1, display: 'flex', flexDirection: 'column' }}>
                <div style={{ fontWeight: 600, fontSize: '12px', color: '#34d399', marginBottom: '12px', letterSpacing: '0.05em' }}>
                  CONTEXT-AWARE AI GENERATED DRAFT RESPONSE (EDITABLE)
                </div>
                <textarea
                  value={liveResponseBuffer}
                  onChange={(e) => setLiveResponseBuffer(e.target.value)}
                  style={{ width: '100%', flex: 1, backgroundColor: '#0b0f19', color: '#cbd5e1', border: '1px solid #1f2937', borderRadius: '8px', padding: '16px', fontSize: '13px', lineHeight: '1.6', resize: 'none', outline: 'none', boxSizing: 'border-box' }}
                />
                <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: '16px' }}>
                  <button
                    onClick={handleTransmitResolutionAction}
                    style={{ display: 'flex', alignItems: 'center', gap: '8px', backgroundColor: '#059669', border: 'none', color: '#ffffff', padding: '10px 24px', borderRadius: '6px', fontWeight: 600, fontSize: '13px', cursor: 'pointer' }}
                  >
                    <Send size={14} /> Approve & Dispatch Reply
                  </button>
                </div>
              </div>
            </>
          ) : (
            <div style={{ flex: 1, backgroundColor: '#111827', borderRadius: '12px', border: '1px solid #1f2937', display: 'flex', flexDirection: 'column', justifyContent: 'center', alignItems: 'center', color: '#4b5563' }}>
              <Mail size={40} style={{ marginBottom: '12px', color: '#374151' }} />
              <p style={{ fontSize: '13px' }}>Select an active tracking ticket profile from the pipeline queue to engage the workspace.</p>
            </div>
          )}
        </div>

      </main>
    </div>
  );
}

export default App;