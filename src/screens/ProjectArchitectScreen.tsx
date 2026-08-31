import React, { useState } from 'react';
import { 
  Code2, 
  Sparkles, 
  FolderTree, 
  FileCode, 
  Play, 
  Copy, 
  Download, 
  Check, 
  Coins, 
  RefreshCw, 
  Eye, 
  Terminal,
  ExternalLink,
  Layers,
  X
} from 'lucide-react';
import { GeneratedProject, GenerationEntity } from '../types';
import { generateAiProject } from '../services/geminiService';

interface ProjectArchitectScreenProps {
  coinBalance: number;
  onDeductCoins: (amount: number, title: string, reason: string) => boolean;
  onSaveGeneration: (gen: GenerationEntity) => void;
  prefillTemplate?: any;
}

export const ProjectArchitectScreen: React.FC<ProjectArchitectScreenProps> = ({
  coinBalance,
  onDeductCoins,
  onSaveGeneration,
  prefillTemplate
}) => {
  const [prompt, setPrompt] = useState(prefillTemplate?.prompt || 'Real-time Crypto Portfolio Tracker with Live Sparklines, Interactive Buy Modal, and Wallet Management');
  const [projectType, setProjectType] = useState(prefillTemplate?.style || 'Web SaaS');
  const [isGenerating, setIsGenerating] = useState(false);
  const [currentProject, setCurrentProject] = useState<GeneratedProject | null>(null);
  const [selectedFileIndex, setSelectedFileIndex] = useState<number>(0);
  const [activeView, setActiveView] = useState<'code' | 'preview'>('preview');
  const [copied, setCopied] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const projectTypes = [
    'Web SaaS',
    'E-Commerce Store',
    'Analytics Dashboard',
    'Landing Page',
    'Mobile Web App',
    'Interactive Game'
  ];

  const sampleIdeas = [
    'AI Content Creation Planner with Kanban drag-and-drop board and token counter',
    'Modern Dark E-Commerce Store with real-time cart drawer and checkout simulator',
    'Fitness Activity Dashboard with interactive calorie burns and weekly goal progress'
  ];

  const handleGenerate = async () => {
    if (!prompt.trim()) {
      setErrorMsg('Please describe the digital project you want to architect.');
      return;
    }
    if (coinBalance < 50) {
      setErrorMsg('Insufficient AI Coins. Project generation requires 50 coins.');
      return;
    }

    const deducted = onDeductCoins(50, 'Full-Stack Project Architect', `Generated ${projectType} software project`);
    if (!deducted) return;

    setErrorMsg(null);
    setIsGenerating(true);

    try {
      const proj = await generateAiProject(prompt, projectType);
      setCurrentProject(proj);
      setSelectedFileIndex(0);
      setActiveView('preview');

      const newGen: GenerationEntity = {
        id: proj.id,
        userId: 'user_default',
        type: 'PROJECT',
        prompt,
        model: 'gemini-2.5-flash',
        status: 'COMPLETED',
        style: projectType,
        projectJson: JSON.stringify(proj),
        isFavorite: false,
        createdAt: Date.now()
      };

      onSaveGeneration(newGen);
    } catch (err: any) {
      setErrorMsg(err?.message || 'Project generation failed.');
    } finally {
      setIsGenerating(false);
    }
  };

  const handleCopyCode = () => {
    if (currentProject && currentProject.files[selectedFileIndex]) {
      navigator.clipboard.writeText(currentProject.files[selectedFileIndex].content);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

  const handleDownloadFiles = () => {
    if (!currentProject) return;
    const blob = new Blob([JSON.stringify(currentProject, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${currentProject.name.toLowerCase().replace(/\s+/g, '-')}-project.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="space-y-6 pb-16">
      
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <span className="px-2.5 py-0.5 rounded-full bg-amber-500/10 border border-amber-500/20 text-amber-400 text-xs font-bold uppercase tracking-wider">
              Full-Stack Architect
            </span>
            <span className="text-xs text-slate-400">Complete Web SaaS & Software</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-black text-white">
            AI Project Architect & Code Generator
          </h1>
        </div>

        <div className="flex items-center gap-2 px-3.5 py-2 rounded-xl bg-slate-900 border border-slate-800 text-xs font-bold text-slate-300">
          <Coins className="w-4 h-4 text-amber-400" />
          <span>Cost: <strong className="text-white">50 Coins</strong> / project</span>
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

      {/* Input Parameters */}
      <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 sm:p-6 shadow-lg space-y-4">
        <div className="flex items-center justify-between">
          <label className="text-xs font-bold text-slate-300 uppercase tracking-wider">
            Application Specs & Functional Requirements
          </label>
        </div>

        <textarea
          value={prompt}
          onChange={(e) => setPrompt(e.target.value)}
          placeholder="Describe your desired full-stack web application, feature modules, database requirements, and user flows..."
          rows={3}
          className="w-full bg-[#090c15] border border-slate-800 rounded-2xl p-4 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-amber-500/60 transition resize-none leading-relaxed"
        />

        {/* Project Archetype Pills */}
        <div className="flex flex-wrap items-center gap-2">
          <span className="text-xs font-bold text-slate-400 mr-1">Archetype:</span>
          {projectTypes.map((pt) => (
            <button
              key={pt}
              onClick={() => setProjectType(pt)}
              className={`px-3 py-1.5 rounded-xl border text-xs font-semibold transition ${
                projectType === pt
                  ? 'bg-amber-500/20 border-amber-400 text-amber-300 shadow-sm'
                  : 'bg-[#090c15] border-slate-800 text-slate-400 hover:text-slate-200'
              }`}
            >
              {pt}
            </button>
          ))}
        </div>

        {/* Sample Ideas */}
        <div className="pt-2 border-t border-slate-800/80">
          <span className="text-[11px] text-slate-400 font-medium block mb-2">Preset Architectures:</span>
          <div className="flex flex-wrap gap-2">
            {sampleIdeas.map((idea, i) => (
              <button
                key={i}
                onClick={() => setPrompt(idea)}
                className="text-left px-3 py-1.5 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-800 text-[11px] text-slate-300 transition line-clamp-1"
              >
                ⚡ {idea.substring(0, 50)}...
              </button>
            ))}
          </div>
        </div>

        {/* Generate Action Button */}
        <button
          onClick={handleGenerate}
          disabled={isGenerating}
          className="w-full py-3.5 px-6 rounded-2xl bg-gradient-to-r from-amber-500 via-orange-500 to-indigo-600 hover:from-amber-400 text-slate-950 font-black text-sm sm:text-base tracking-wider shadow-xl shadow-amber-500/20 transition-all active:scale-[0.99] flex items-center justify-center gap-2 disabled:opacity-60"
        >
          {isGenerating ? (
            <>
              <RefreshCw className="w-5 h-5 text-slate-950 animate-spin" />
              <span>Architecting Full-Stack Application...</span>
            </>
          ) : (
            <>
              <Code2 className="w-5 h-5 text-slate-950" />
              <span>Generate Full-Stack Project (50 Coins)</span>
            </>
          )}
        </button>
      </div>

      {/* Project Output View (Files + Editor + Live Preview) */}
      {currentProject ? (
        <div className="bg-[#0e1424] border border-slate-800 rounded-3xl overflow-hidden shadow-xl">
          
          {/* Top Bar with Project Meta and View Toggles */}
          <div className="p-4 bg-[#090c15] border-b border-slate-800 flex flex-wrap items-center justify-between gap-3">
            <div>
              <h3 className="font-bold text-base text-white flex items-center gap-2">
                <span>{currentProject.name}</span>
                <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-indigo-500/20 text-indigo-300 border border-indigo-500/30">
                  {currentProject.projectType}
                </span>
              </h3>
              <p className="text-xs text-slate-400">{currentProject.description}</p>
            </div>

            <div className="flex items-center gap-2">
              {/* View Switcher: Code vs Preview */}
              <div className="flex bg-slate-900 p-1 rounded-xl border border-slate-800">
                <button
                  onClick={() => setActiveView('preview')}
                  className={`px-3 py-1 rounded-lg text-xs font-bold flex items-center gap-1.5 transition ${
                    activeView === 'preview'
                      ? 'bg-indigo-600 text-white shadow-md'
                      : 'text-slate-400 hover:text-slate-200'
                  }`}
                >
                  <Eye className="w-3.5 h-3.5" />
                  <span>Live App Preview</span>
                </button>

                <button
                  onClick={() => setActiveView('code')}
                  className={`px-3 py-1 rounded-lg text-xs font-bold flex items-center gap-1.5 transition ${
                    activeView === 'code'
                      ? 'bg-indigo-600 text-white shadow-md'
                      : 'text-slate-400 hover:text-slate-200'
                  }`}
                >
                  <FileCode className="w-3.5 h-3.5" />
                  <span>Source Code</span>
                </button>
              </div>

              {/* Actions */}
              <button
                onClick={handleCopyCode}
                className="p-2 rounded-xl bg-slate-900 border border-slate-800 text-slate-300 hover:text-white transition"
                title="Copy File Code"
              >
                {copied ? <Check className="w-4 h-4 text-emerald-400" /> : <Copy className="w-4 h-4" />}
              </button>

              <button
                onClick={handleDownloadFiles}
                className="p-2 rounded-xl bg-slate-900 border border-slate-800 text-slate-300 hover:text-white transition"
                title="Export Project Files JSON"
              >
                <Download className="w-4 h-4" />
              </button>
            </div>
          </div>

          {/* Body */}
          {activeView === 'preview' ? (
            <div className="p-4 bg-slate-950">
              <div className="rounded-2xl overflow-hidden border border-slate-800 bg-white h-[600px] w-full">
                <iframe
                  title="Live Generated App Preview"
                  srcDoc={currentProject.previewHtml || currentProject.files[0]?.content}
                  className="w-full h-full border-0"
                  sandbox="allow-scripts allow-same-origin"
                />
              </div>
            </div>
          ) : (
            <div className="grid md:grid-cols-12 min-h-[500px]">
              
              {/* File Tree Navigator */}
              <div className="md:col-span-3 bg-[#090c15] border-r border-slate-800 p-4 space-y-2">
                <span className="text-[11px] font-bold text-slate-400 uppercase tracking-wider block mb-2">
                  Generated Project Files
                </span>
                {currentProject.files.map((file, idx) => (
                  <button
                    key={file.path}
                    onClick={() => setSelectedFileIndex(idx)}
                    className={`w-full text-left px-3 py-2 rounded-xl text-xs font-mono flex items-center gap-2 transition ${
                      selectedFileIndex === idx
                        ? 'bg-indigo-600/20 text-cyan-300 border border-cyan-500/40 font-bold'
                        : 'text-slate-400 hover:bg-slate-900 hover:text-slate-200'
                    }`}
                  >
                    <FileCode className="w-3.5 h-3.5 shrink-0" />
                    <span className="truncate">{file.name}</span>
                  </button>
                ))}
              </div>

              {/* Code Viewer */}
              <div className="md:col-span-9 bg-[#070a12] p-4 overflow-x-auto">
                <div className="flex items-center justify-between pb-3 mb-3 border-b border-slate-800 text-xs font-mono text-slate-400">
                  <span>{currentProject.files[selectedFileIndex]?.path}</span>
                  <span className="uppercase">{currentProject.files[selectedFileIndex]?.language}</span>
                </div>
                <pre className="text-xs font-mono text-slate-200 leading-relaxed overflow-x-auto">
                  <code>{currentProject.files[selectedFileIndex]?.content}</code>
                </pre>
              </div>

            </div>
          )}

        </div>
      ) : (
        <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-10 text-center space-y-3">
          <div className="w-16 h-16 rounded-2xl bg-slate-900 border border-slate-800 flex items-center justify-center text-slate-600 mx-auto">
            <Code2 className="w-8 h-8" />
          </div>
          <p className="text-sm font-bold text-slate-300">Software Architect Ready</p>
          <p className="text-xs text-slate-500 max-w-sm mx-auto">
            Configure your application specifications above to generate full-stack files, reactive components, and live interactive prototypes.
          </p>
        </div>
      )}

    </div>
  );
};
