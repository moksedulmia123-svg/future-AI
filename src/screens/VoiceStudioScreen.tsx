import React, { useState } from 'react';
import { 
  Mic, 
  Play, 
  Pause, 
  Volume2, 
  Download, 
  Share2, 
  Sparkles, 
  Coins, 
  RefreshCw, 
  Globe, 
  Sliders, 
  Radio,
  X
} from 'lucide-react';
import { GenerationEntity } from '../types';
import { generateAiVoice } from '../services/geminiService';

interface VoiceStudioScreenProps {
  coinBalance: number;
  onDeductCoins: (amount: number, title: string, reason: string) => boolean;
  onSaveGeneration: (gen: GenerationEntity) => void;
}

export const VoiceStudioScreen: React.FC<VoiceStudioScreenProps> = ({
  coinBalance,
  onDeductCoins,
  onSaveGeneration
}) => {
  const [text, setText] = useState('Welcome to Future AI. Experience next-generation voice synthesis with emotional depth and studio clarity.');
  const [selectedLang, setSelectedLang] = useState('English (US)');
  const [selectedVoice, setSelectedVoice] = useState('Kore');
  const [speakingStyle, setSpeakingStyle] = useState('Narrator');
  const [speed, setSpeed] = useState(1.0);
  const [isGenerating, setIsGenerating] = useState(false);
  const [isPlaying, setIsPlaying] = useState(false);
  const [currentResult, setCurrentResult] = useState<GenerationEntity | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const languages = [
    'English (US)',
    'English (UK)',
    'Bengali (বাংলা)',
    'Spanish (Español)',
    'French (Français)',
    'German (Deutsch)',
    'Japanese (日本語)',
    'Hindi (हिन्दी)',
    'Arabic (العربية)'
  ];

  const voices = [
    { name: 'Kore', gender: 'Female', desc: 'Warm, clear studio narrator' },
    { name: 'Fenrir', gender: 'Male', desc: 'Deep, cinematic authority' },
    { name: 'Puck', gender: 'Male', desc: 'Upbeat, energetic & youth' },
    { name: 'Aoede', gender: 'Female', desc: 'Soft, intimate storytelling' },
    { name: 'Zephyr', gender: 'Neutral', desc: 'Calm, meditative & soothing' },
    { name: 'Leda', gender: 'Female', desc: 'Expressive, dramatic presenter' }
  ];

  const speakingStyles = [
    'Narrator',
    'Dramatic',
    'Energetic',
    'Whispering',
    'Professional',
    'Casual'
  ];

  const sampleScripts = [
    'Welcome to Future AI. Experience next-generation voice synthesis with emotional depth and studio clarity.',
    'In a world where technology and human imagination converge, anything is possible. Start creating today.',
    'Breaking news: Scientists have made a breakthrough discovery that could change how we generate creative digital media forever.',
    'আজকের বিশেষ পর্বে আপনাদের সবাইকে স্বাগত জানাচ্ছি। কৃত্রিম বুদ্ধিমত্তা দিয়ে যেকোনো ভাষা এখন নিখুঁতভাবে বলা সম্ভব।'
  ];

  const handleGenerate = async () => {
    if (!text.trim()) {
      setErrorMsg('Please enter the text you want to synthesize into speech.');
      return;
    }
    if (coinBalance < 20) {
      setErrorMsg('Insufficient AI Coins. Voice synthesis requires 20 coins.');
      return;
    }

    const deducted = onDeductCoins(20, 'AI Voice Synthesis', `Synthesized speech in ${selectedLang} (${selectedVoice})`);
    if (!deducted) return;

    setErrorMsg(null);
    setIsGenerating(true);

    try {
      const res = await generateAiVoice(text, selectedLang, selectedVoice, speakingStyle, speed);
      
      const newGen: GenerationEntity = {
        id: 'gen_voice_' + Date.now(),
        userId: 'user_default',
        type: 'VOICE',
        prompt: text,
        model: 'gemini-2.5-flash',
        status: 'COMPLETED',
        outputUrl: res.audioUrl,
        audioDurationSeconds: res.durationSeconds,
        style: speakingStyle,
        metadataJson: JSON.stringify({ language: selectedLang, voice: selectedVoice, speed }),
        isFavorite: false,
        createdAt: Date.now()
      };

      setCurrentResult(newGen);
      onSaveGeneration(newGen);
    } catch (err: any) {
      setErrorMsg(err?.message || 'Voice synthesis failed.');
    } finally {
      setIsGenerating(false);
    }
  };

  const handlePlayAudio = () => {
    if ('speechSynthesis' in window) {
      if (window.speechSynthesis.speaking) {
        window.speechSynthesis.cancel();
        setIsPlaying(false);
        return;
      }
      const utterance = new SpeechSynthesisUtterance(text);
      utterance.rate = speed;
      utterance.onend = () => setIsPlaying(false);
      utterance.onerror = () => setIsPlaying(false);
      setIsPlaying(true);
      window.speechSynthesis.speak(utterance);
    }
  };

  return (
    <div className="space-y-6 pb-16">
      
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <span className="px-2.5 py-0.5 rounded-full bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-xs font-bold uppercase tracking-wider">
              Neural Acoustic Studio
            </span>
            <span className="text-xs text-slate-400">Natural Multi-Lingual Speech</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-black text-white">
            Next-Gen Voice Synthesis Studio
          </h1>
        </div>

        <div className="flex items-center gap-2 px-3.5 py-2 rounded-xl bg-slate-900 border border-slate-800 text-xs font-bold text-slate-300">
          <Coins className="w-4 h-4 text-amber-400" />
          <span>Cost: <strong className="text-white">20 Coins</strong> / synthesis</span>
        </div>
      </div>

      {errorMsg && (
        <div className="p-4 rounded-2xl bg-rose-500/10 border border-rose-500/30 text-rose-300 text-xs font-semibold flex items-center justify-between">
          <span>{errorMsg}</span>
          <button onClick={() => setErrorMsg(null)} className="text-rose-400 hover:text-white">
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Main Studio Grid */}
      <div className="grid lg:grid-cols-12 gap-6">
        
        {/* Left Column: Script & Voice Setup */}
        <div className="lg:col-span-7 space-y-6">
          
          {/* Script Box */}
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg space-y-4">
            <div className="flex items-center justify-between">
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider">
                Vocal Script / Dialogue
              </label>
              <span className="text-xs font-mono text-slate-400">
                {text.length} characters
              </span>
            </div>

            <textarea
              value={text}
              onChange={(e) => setText(e.target.value)}
              placeholder="Enter spoken text in any language..."
              rows={4}
              className="w-full bg-[#090c15] border border-slate-800 rounded-2xl p-4 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-emerald-500/60 transition resize-none leading-relaxed"
            />

            {/* Sample Scripts */}
            <div>
              <span className="text-[11px] text-slate-400 font-medium block mb-2">Preset Scripts:</span>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {sampleScripts.map((s, i) => (
                  <button
                    key={i}
                    onClick={() => setText(s)}
                    className="text-left px-3 py-2 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-800 text-[11px] text-slate-300 transition line-clamp-1"
                  >
                    🎙️ {s.substring(0, 42)}...
                  </button>
                ))}
              </div>
            </div>
          </div>

          {/* Voice Models & Language */}
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg space-y-4">
            
            {/* Language Selector */}
            <div>
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block mb-2">
                Language & Accent
              </label>
              <div className="flex flex-wrap gap-2">
                {languages.map((lang) => (
                  <button
                    key={lang}
                    onClick={() => setSelectedLang(lang)}
                    className={`px-3 py-1.5 rounded-xl border text-xs font-semibold transition ${
                      selectedLang === lang
                        ? 'bg-emerald-600/20 border-emerald-400 text-emerald-300 shadow-sm'
                        : 'bg-[#090c15] border-slate-800 text-slate-400 hover:text-slate-200'
                    }`}
                  >
                    {lang}
                  </button>
                ))}
              </div>
            </div>

            {/* Voice Persona Grid */}
            <div>
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block mb-2">
                Voice Actor Model
              </label>
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
                {voices.map((v) => {
                  const isSelected = selectedVoice === v.name;
                  return (
                    <button
                      key={v.name}
                      onClick={() => setSelectedVoice(v.name)}
                      className={`p-3 rounded-2xl border text-left transition ${
                        isSelected
                          ? 'bg-emerald-600/20 border-emerald-400 text-white shadow-md shadow-emerald-500/20'
                          : 'bg-[#090c15] border-slate-800 text-slate-400 hover:border-slate-700'
                      }`}
                    >
                      <div className="flex items-center justify-between mb-1">
                        <span className="font-bold text-xs text-white">{v.name}</span>
                        <span className="text-[10px] text-emerald-400 font-semibold">{v.gender}</span>
                      </div>
                      <p className="text-[10px] text-slate-400 line-clamp-1">{v.desc}</p>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Speaking Direction & Speed */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-3 border-t border-slate-800/80">
              <div>
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block mb-2">
                  Tone Style
                </label>
                <div className="flex flex-wrap gap-1.5">
                  {speakingStyles.map((st) => (
                    <button
                      key={st}
                      onClick={() => setSpeakingStyle(st)}
                      className={`px-2.5 py-1 rounded-lg border text-xs font-semibold ${
                        speakingStyle === st
                          ? 'bg-emerald-500/20 border-emerald-400 text-emerald-300'
                          : 'bg-[#090c15] border-slate-800 text-slate-400'
                      }`}
                    >
                      {st}
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <div className="flex items-center justify-between mb-2">
                  <label className="text-xs font-bold text-slate-300 uppercase tracking-wider">
                    Speech Speed
                  </label>
                  <span className="text-xs font-mono font-bold text-emerald-400">{speed}x</span>
                </div>
                <input
                  type="range"
                  min="0.5"
                  max="2.0"
                  step="0.1"
                  value={speed}
                  onChange={(e) => setSpeed(parseFloat(e.target.value))}
                  className="w-full accent-emerald-400 cursor-pointer"
                />
              </div>
            </div>

          </div>

          {/* Action Button */}
          <button
            onClick={handleGenerate}
            disabled={isGenerating}
            className="w-full py-4 px-6 rounded-2xl bg-gradient-to-r from-emerald-600 via-teal-600 to-cyan-600 hover:from-emerald-500 text-white font-black text-sm sm:text-base tracking-wider shadow-xl shadow-emerald-600/30 transition-all active:scale-[0.99] flex items-center justify-center gap-2 disabled:opacity-60"
          >
            {isGenerating ? (
              <>
                <RefreshCw className="w-5 h-5 text-emerald-300 animate-spin" />
                <span>Synthesizing Studio Audio...</span>
              </>
            ) : (
              <>
                <Mic className="w-5 h-5 text-emerald-300" />
                <span>Generate Voice Speech (20 Coins)</span>
              </>
            )}
          </button>

        </div>

        {/* Right Column: Audio Monitor */}
        <div className="lg:col-span-5 space-y-4">
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg h-full flex flex-col justify-between">
            <div>
              <div className="flex items-center justify-between mb-4">
                <span className="text-xs font-bold text-slate-300 uppercase tracking-wider">
                  Audio Output Player
                </span>
                {currentResult && (
                  <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
                    WAV 48kHz Ready
                  </span>
                )}
              </div>

              {/* Waveform Visualizer simulation */}
              <div className="relative h-48 w-full rounded-2xl bg-[#090c15] border border-slate-800 p-6 flex flex-col items-center justify-center">
                {/* Audio Waves bars */}
                <div className="flex items-center justify-center gap-1.5 h-20 w-full mb-4">
                  {[24, 48, 70, 92, 40, 85, 30, 95, 60, 45, 80, 55, 35, 65, 90, 40, 20].map((h, i) => (
                    <div
                      key={i}
                      className={`w-1.5 rounded-full transition-all duration-300 ${
                        isPlaying
                          ? 'bg-gradient-to-t from-emerald-500 to-cyan-400 animate-pulse'
                          : currentResult
                          ? 'bg-emerald-500/60'
                          : 'bg-slate-800'
                      }`}
                      style={{
                        height: isPlaying ? `${Math.max(12, Math.round(h * Math.random()))}px` : `${h * 0.5}px`
                      }}
                    />
                  ))}
                </div>

                {/* Play Controller */}
                <div className="flex items-center gap-3">
                  <button
                    onClick={handlePlayAudio}
                    className="p-4 rounded-2xl bg-emerald-500 hover:bg-emerald-400 text-slate-950 shadow-lg shadow-emerald-500/30 transition-transform active:scale-95 font-bold"
                  >
                    {isPlaying ? <Pause className="w-6 h-6 fill-current" /> : <Play className="w-6 h-6 fill-current" />}
                  </button>
                </div>
              </div>
            </div>

            {currentResult ? (
              <div className="mt-4 pt-4 border-t border-slate-800 space-y-2">
                <p className="text-xs text-slate-300 line-clamp-2 italic">
                  "{currentResult.prompt}"
                </p>
                <div className="flex items-center justify-between text-[11px] text-emerald-400 font-semibold">
                  <span>{selectedLang} • {selectedVoice}</span>
                  <span className="text-slate-400">{speakingStyle} ({speed}x)</span>
                </div>
              </div>
            ) : (
              <div className="text-center p-6 text-xs text-slate-500">
                Studio standby. Configure your voice persona and click generate to listen live.
              </div>
            )}
          </div>
        </div>

      </div>

    </div>
  );
};
