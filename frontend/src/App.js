import React, { useState } from 'react';
import Header from './components/Header';
import Stepper from './components/Stepper';
import UploadPanel from './components/UploadPanel';
import LoadingPanel from './components/LoadingPanel';
import ResultsPanel from './components/ResultsPanel';

// Steps: 1 = upload, 2 = loading, 3 = results
export default function App() {
  const [step, setStep] = useState(1);
  const [error, setError] = useState('');
  const [results, setResults] = useState(null);
  const [loadMsg, setLoadMsg] = useState({ title: '', sub: '', progress: 0 });

  const loadSteps = [
    { title: 'Scanning resume...', sub: '// extracting text with Apache Tika', progress: 20 },
    { title: 'Parsing sections...', sub: '// identifying experience, education, skills', progress: 35 },
    { title: 'Extracting skills...', sub: '// matching against 500+ skill database', progress: 50 },
    { title: 'Scoring ATS compatibility...', sub: '// rule-based analysis engine', progress: 70 },
    { title: 'Computing job match...', sub: '// TF-IDF cosine similarity', progress: 85 },
    { title: 'Generating suggestions...', sub: '// almost done', progress: 95 },
  ];

  const handleAnalyze = async (file, jobDescription) => {
    setError('');
    setStep(2);

    let idx = 0;
    setLoadMsg(loadSteps[0]);
    const interval = setInterval(() => {
      idx = Math.min(idx + 1, loadSteps.length - 1);
      setLoadMsg(loadSteps[idx]);
    }, 1800);

    try {
      const formData = new FormData();
      formData.append('resume', file);
      if (jobDescription) formData.append('jobDescription', jobDescription);

      const res = await fetch('/api/analyze', {
        method: 'POST',
        body: formData,
      });

      const data = await res.json();
      clearInterval(interval);

      if (!res.ok) {
        setError(data.error || 'Analysis failed. Please try again.');
        setStep(1);
        return;
      }

      setLoadMsg(prev => ({ ...prev, progress: 100 }));
      setTimeout(() => {
        setResults(data.data);
        setStep(3);
      }, 400);
    } catch (err) {
      clearInterval(interval);
      setError('Analysis failed. Make sure the backend is running on port 8080.');
      setStep(1);
    }
  };

  const handleReset = () => {
    setStep(1);
    setResults(null);
    setError('');
  };

  return (
    <div style={{ maxWidth: 700, margin: '0 auto', padding: '1.5rem 1rem 4rem' }}>
      <Header />
      <Stepper currentStep={step} />

      {step === 1 && (
        <UploadPanel onAnalyze={handleAnalyze} error={error} />
      )}
      {step === 2 && (
        <LoadingPanel message={loadMsg} />
      )}
      {step === 3 && results && (
        <ResultsPanel data={results} onReset={handleReset} />
      )}
    </div>
  );
}
