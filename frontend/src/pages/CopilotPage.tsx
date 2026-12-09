import { useEffect, useState, type FormEvent } from 'react';
import api from '../api/client';

export default function CopilotPage() {
  const [question, setQuestion] = useState('What is the current expiry risk summary?');
  const [answer, setAnswer] = useState('');
  const [history, setHistory] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);

  const load = () => api.get('/copilot/history')
    .then(r => setHistory(r.data?.data || []))
    .catch(() => setHistory([]));

  useEffect(() => { load(); }, []);

  const ask = async (event: FormEvent) => {
    event.preventDefault();
    setLoading(true);
    setAnswer('');
    try {
      const response = await api.post('/copilot/query', {
        question,
        askedBy: localStorage.getItem('pharmaguard_name') || 'Pharmacy User'
      });
      const data = response.data?.data;
      if (data?.success === false) throw new Error(data.errorMessage);
      setAnswer(data?.answer || data?.responseText || data?.response || 'No response returned.');
      load();
    } catch (error: any) {
      setAnswer(error?.response?.data?.message || error?.message || 'Unable to reach the Copilot service.');
    } finally {
      setLoading(false);
    }
  };

  const suggestions = [
    'Which batches expire next month?',
    'How much stock value is at risk?',
    'Are there recalled batches?',
    'How many inventory discrepancies are unresolved?'
  ];

  return (
    <div className="page">
      <div className="page-heading">
        <div><span className="eyebrow">Operational intelligence</span><h1>AI Copilot</h1></div>
      </div>
      <div className="grid copilot-grid">
        <section className="panel copilot-chat">
          <h2>Ask about your pharmacy</h2>
          <div className="suggestions">
            {suggestions.map(suggestion => <button key={suggestion} onClick={() => setQuestion(suggestion)}>{suggestion}</button>)}
          </div>
          <form onSubmit={ask}>
            <textarea value={question} onChange={event => setQuestion(event.target.value)} rows={4} required />
            <button className="primary-button" disabled={loading}>{loading ? 'Thinking...' : 'Ask Copilot'}</button>
          </form>
          {answer && <div className="copilot-answer"><strong>PharmaGuard insight</strong><p>{answer}</p></div>}
        </section>
        <aside className="panel">
          <h2>Recent questions</h2>
          {history.length === 0 ? <div className="empty">No Copilot history yet.</div> : (
            <div className="data-list">
              {history.slice(0, 8).map((item: any) => (
                <div className="data-row" key={item.id || item.queryText}>
                  <div><strong>{item.queryText || item.question}</strong><small>{item.success === false ? 'Failed' : 'Answered'} • {item.modelUsed || 'Rule-based/Gemini'}</small></div>
                </div>
              ))}
            </div>
          )}
        </aside>
      </div>
    </div>
  );
}
