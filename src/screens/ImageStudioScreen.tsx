import React, { useState, useEffect } from 'react';
import { 
  Sparkles, 
  Wand2, 
  Download, 
  ZoomIn, 
  RefreshCw, 
  Coins, 
  Upload, 
  Sliders, 
  Layers, 
  X,
  Check,
  Send,
  RotateCw,
  Copy,
  AlertCircle,
  Eye,
  FileDown
} from 'lucide-react';
import { GenerationEntity } from '../types';
import { generateAiImage, enhancePromptWithAi } from '../services/geminiService';

interface ImageStudioScreenProps {
  coinBalance: number;
  onDeductCoins: (amount: number, title: string, reason: string) => boolean;
  onSaveGeneration: (gen: GenerationEntity) => void;
  prefillTemplate?: any;
}

export const ImageStudioScreen: React.FC<ImageStudioScreenProps> = ({
  coinBalance,
  onDeductCoins,
  onSaveGeneration,
  prefillTemplate
}) => {
  const [prompt, setPrompt] = useState(prefillTemplate?.prompt || '');
  const [negativePrompt, setNegativePrompt] = useState('');
  const [showNegativePrompt, setShowNegativePrompt] = useState(false);
  const [selectedStyle, setSelectedStyle] = useState(prefillTemplate?.style || 'Photorealistic');
  const [aspectRatio, setAspectRatio] = useState(prefillTemplate?.aspectRatio || '1:1');
  const [quality, setQuality] = useState('8K Ultra');
  
  // Image to image
  const [referenceImage, setReferenceImage] = useState<string | null>(null);
  const [isEnhancing, setIsEnhancing] = useState(false);
  const [isGenerating, setIsGenerating] = useState(false);
  const [currentResult, setCurrentResult] = useState<GenerationEntity | null>(null);
  const [zoomModal, setZoomModal] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [copiedPrompt, setCopiedPrompt] = useState(false);
  const [downloadSuccess, setDownloadSuccess] = useState(false);

  // Sync prefill template changes
  useEffect(() => {
    if (prefillTemplate) {
      if (prefillTemplate.prompt) setPrompt(prefillTemplate.prompt);
      if (prefillTemplate.style) setSelectedStyle(prefillTemplate.style);
      if (prefillTemplate.aspectRatio) setAspectRatio(prefillTemplate.aspectRatio);
      
      if (prefillTemplate.autoGenerate && prefillTemplate.prompt) {
        // Auto trigger generation for seamless one-click experience
        setTimeout(() => {
          handleGenerateWithParams(
            prefillTemplate.prompt, 
            prefillTemplate.aspectRatio || '1:1', 
            prefillTemplate.style || 'Photorealistic'
          );
        }, 100);
      }
    }
  }, [prefillTemplate]);

  const styles = [
    'Photorealistic',
    'Cinematic Movie',
    'Anime / Manga',
    'Cyberpunk 2077',
    '3D Render / Pixar',
    'Dark Fantasy',
    'Oil Painting',
    'Minimalist Vector',
    'Vintage 90s Film'
  ];

  const aspectRatios = [
    { label: '1:1', desc: 'Square (1024x1024)', icon: '■' },
    { label: '16:9', desc: 'Landscape (1280x720)', icon: '▬' },
    { label: '9:16', desc: 'Vertical Reel (720x1280)', icon: '▮' },
    { label: '4:3', desc: 'Photo (1024x768)', icon: '▰' },
    { label: '3:4', desc: 'Portrait (768x1024)', icon: '▰' }
  ];

  const samplePrompts = [
    'Futuristic electric supercar speeding through neon-lit Tokyo expressway during heavy rain, volumetric reflections, 8k',
    'Commercial macro photography of premium obsidian mechanical watch with gold accents and water droplets',
    'Mythical bioluminescent dragon resting on ancient temple ruins at midnight, starry celestial aurora sky',
    'Fluffy cute golden retriever puppy wearing astronaut helmet on Mars, hyperrealistic studio lighting'
  ];

  const handleEnhancePrompt = async () => {
    if (!prompt.trim()) {
      setErrorMsg('Please enter a base prompt to enhance.');
      return;
    }
    if (coinBalance < 5) {
      setErrorMsg('Insufficient AI Coins. Prompt enhancement requires 5 coins.');
      return;
    }

    const deducted = onDeductCoins(5, 'Prompt Enhancer ✨', 'Optimized prompt with 8K cinematic details');
    if (!deducted) return;

    setErrorMsg(null);
    setIsEnhancing(true);
    try {
      const enhanced = await enhancePromptWithAi(prompt, 'image');
      setPrompt(enhanced);
    } catch (e) {
      console.error(e);
    } finally {
      setIsEnhancing(false);
    }
  };

  const handleGenerateWithParams = async (
    targetPrompt: string, 
    targetAspectRatio: string, 
    targetStyle: string,
    targetNegativePrompt?: string
  ) => {
    if (!targetPrompt.trim()) {
      setErrorMsg('Please describe what photo you want to create.');
      return;
    }
    if (coinBalance < 30) {
      setErrorMsg('Insufficient AI Coins. Image generation requires 30 coins.');
      return;
    }

    const deducted = onDeductCoins(30, '8K Photo Diffusion', `Generated ${targetStyle} photo (${targetAspectRatio})`);
    if (!deducted) return;

    setErrorMsg(null);
    setIsGenerating(true);

    try {
      const res = await generateAiImage(targetPrompt, targetAspectRatio, targetStyle, targetNegativePrompt);
      const newGen: GenerationEntity = {
        id: 'gen_' + Date.now(),
        userId: 'user_default',
        type: 'IMAGE',
        prompt: targetPrompt,
        model: 'flux-diffusion-ultra-8k',
        status: 'COMPLETED',
        outputUrl: res.imageUrl,
        base64Data: res.base64Data,
        aspectRatio: targetAspectRatio,
        style: targetStyle,
        isFavorite: false,
        createdAt: Date.now()
      };

      setCurrentResult(newGen);
      onSaveGeneration(newGen);
    } catch (err: any) {
      console.error('Image generation error:', err);
      setErrorMsg(err?.message || 'Failed to generate photo. Please check connection and retry.');
    } finally {
      setIsGenerating(false);
    }
  };

  const handleGenerate = () => {
    handleGenerateWithParams(prompt, aspectRatio, selectedStyle, showNegativePrompt ? negativePrompt : undefined);
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if ((e.key === 'Enter' && !e.shiftKey) || (e.key === 'Enter' && (e.metaKey || e.ctrlKey))) {
      e.preventDefault();
      if (!isGenerating && prompt.trim()) {
        handleGenerate();
      }
    }
  };

  const handleCopyPrompt = () => {
    if (currentResult?.prompt) {
      navigator.clipboard?.writeText(currentResult.prompt);
      setCopiedPrompt(true);
      setTimeout(() => setCopiedPrompt(false), 2000);
    }
  };

  const handleImageUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = () => {
        setReferenceImage(reader.result as string);
      };
      reader.readAsDataURL(file);
    }
  };

  const triggerDownload = (url: string, filename: string) => {
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    setDownloadSuccess(true);
    setTimeout(() => setDownloadSuccess(false), 2500);
  };

  return (
    <div className="space-y-6 pb-16">
      
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <span className="px-2.5 py-0.5 rounded-full bg-cyan-500/10 border border-cyan-500/20 text-cyan-400 text-xs font-bold uppercase tracking-wider">
              Flux Diffusion Engine 3.0
            </span>
            <span className="text-xs text-slate-400">8K Ultra Synthesis</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-black text-white">
            Photorealistic AI Photo Studio
          </h1>
        </div>

        <div className="flex items-center gap-2 px-3.5 py-2 rounded-xl bg-slate-900 border border-slate-800 text-xs font-bold text-slate-300">
          <Coins className="w-4 h-4 text-amber-400" />
          <span>Cost: <strong className="text-white">30 Coins</strong> / photo</span>
        </div>
      </div>

      {errorMsg && (
        <div className="p-4 rounded-2xl bg-rose-500/10 border border-rose-500/30 text-rose-300 text-xs font-semibold flex items-center justify-between">
          <div className="flex items-center gap-2">
            <AlertCircle className="w-4 h-4 text-rose-400 shrink-0" />
            <span>{errorMsg}</span>
          </div>
          <button onClick={() => setErrorMsg(null)} className="text-rose-400 hover:text-white">
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Main Studio Grid */}
      <div className="grid lg:grid-cols-12 gap-6">
        
        {/* Left Column: Prompt & Parameters */}
        <div className="lg:col-span-7 space-y-6">
          
          {/* Prompt Box */}
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg space-y-4">
            <div className="flex items-center justify-between">
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider">
                Photo Description / Text Prompt
              </label>
              
              <button
                id="image-enhance-prompt-btn"
                onClick={handleEnhancePrompt}
                disabled={isEnhancing}
                className="px-3 py-1 rounded-lg bg-indigo-500/20 hover:bg-indigo-500/30 border border-indigo-500/40 text-indigo-300 text-xs font-bold transition flex items-center gap-1.5 disabled:opacity-50"
              >
                <Sparkles className="w-3.5 h-3.5 text-cyan-400 animate-spin" style={{ animationDuration: '3s' }} />
                <span>{isEnhancing ? 'Optimizing...' : 'Enhance Prompt ✨ (5 coins)'}</span>
              </button>
            </div>

            <div className="relative">
              <textarea
                id="image-prompt-input"
                value={prompt}
                onChange={(e) => setPrompt(e.target.value)}
                onKeyDown={handleKeyDown}
                placeholder="Type any scene or photo you want to generate (e.g. A cute white cat wearing gold sunglasses on a yacht, cinematic 8k photo)... Press Enter ↵ to generate!"
                rows={4}
                className="w-full bg-[#090c15] border border-slate-800 rounded-2xl p-4 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-cyan-500/60 transition resize-none leading-relaxed"
              />
              
              <div className="absolute bottom-3 right-3 flex items-center gap-2">
                {prompt && (
                  <button
                    onClick={() => setPrompt('')}
                    className="p-1.5 rounded-lg bg-slate-800/80 hover:bg-slate-800 text-slate-400 hover:text-white text-xs transition"
                    title="Clear prompt"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                )}

                <button
                  id="image-quick-send-btn"
                  onClick={handleGenerate}
                  disabled={isGenerating || !prompt.trim()}
                  className="px-3.5 py-1.5 rounded-xl bg-gradient-to-r from-indigo-600 to-cyan-500 hover:from-indigo-500 hover:to-cyan-400 text-white font-bold text-xs shadow-md transition flex items-center gap-1.5 disabled:opacity-40"
                  title="Send prompt & generate photo (Enter)"
                >
                  {isGenerating ? (
                    <RefreshCw className="w-3.5 h-3.5 animate-spin" />
                  ) : (
                    <Send className="w-3.5 h-3.5" />
                  )}
                  <span>{isGenerating ? 'Generating...' : 'Send'}</span>
                </button>
              </div>
            </div>

            <div className="flex items-center justify-between text-[11px] text-slate-500 px-1">
              <span>Tip: Press <strong className="text-slate-400">Enter ↵</strong> to generate immediately</span>
              <span>30 AI Coins / generation</span>
            </div>

            {/* Quick Inspiration Pills */}
            <div>
              <span className="text-[11px] text-slate-400 font-medium block mb-2">Prompt Ideas:</span>
              <div className="flex flex-wrap gap-2">
                {samplePrompts.map((p, i) => (
                  <button
                    key={i}
                    onClick={() => setPrompt(p)}
                    className="text-left px-3 py-1.5 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-800 text-[11px] text-slate-300 transition line-clamp-1 max-w-full"
                  >
                    💡 {p.substring(0, 48)}...
                  </button>
                ))}
              </div>
            </div>

            {/* Negative Prompt Toggle */}
            <div>
              <button
                onClick={() => setShowNegativePrompt(!showNegativePrompt)}
                className="text-xs font-semibold text-slate-400 hover:text-slate-200 flex items-center gap-1.5"
              >
                <span>{showNegativePrompt ? '− Hide Negative Prompt' : '+ Add Negative Prompt (Avoid items)'}</span>
              </button>
              
              {showNegativePrompt && (
                <input
                  type="text"
                  value={negativePrompt}
                  onChange={(e) => setNegativePrompt(e.target.value)}
                  placeholder="e.g. blurry, low quality, distorted, extra limbs, watermark"
                  className="mt-2 w-full bg-[#090c15] border border-slate-800 rounded-xl px-4 py-2.5 text-xs text-white placeholder-slate-500 focus:outline-none focus:border-cyan-500/60"
                />
              )}
            </div>
          </div>

          {/* Style Selector */}
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg space-y-3">
            <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block">
              Artistic Style & Aesthetic
            </label>

            <div className="grid grid-cols-3 sm:grid-cols-3 gap-2.5">
              {styles.map((st) => {
                const isSelected = selectedStyle === st;
                return (
                  <button
                    key={st}
                    id={`image-style-${st.toLowerCase().replace(/[^a-z0-9]/g, '-')}`}
                    onClick={() => setSelectedStyle(st)}
                    className={`py-2.5 px-3 rounded-xl border text-xs font-semibold transition-all ${
                      isSelected
                        ? 'bg-gradient-to-r from-indigo-900/80 to-cyan-950/80 border-cyan-400 text-cyan-300 shadow-md shadow-cyan-500/20'
                        : 'bg-[#090c15] border-slate-800 text-slate-400 hover:text-slate-200 hover:border-slate-700'
                    }`}
                  >
                    {st}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Aspect Ratio & Quality */}
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg space-y-4">
            <div className="space-y-2">
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block">
                Aspect Ratio
              </label>
              <div className="grid grid-cols-2 sm:grid-cols-5 gap-2">
                {aspectRatios.map((ar) => {
                  const isSelected = aspectRatio === ar.label;
                  return (
                    <button
                      key={ar.label}
                      id={`image-aspect-${ar.label.replace(':', '-')}`}
                      onClick={() => setAspectRatio(ar.label)}
                      className={`p-3 rounded-xl border text-center transition-all ${
                        isSelected
                          ? 'bg-indigo-600/20 border-cyan-400 text-cyan-300 font-bold'
                          : 'bg-[#090c15] border-slate-800 text-slate-400 hover:text-slate-200'
                      }`}
                    >
                      <span className="text-sm block">{ar.icon}</span>
                      <span className="text-xs font-bold block mt-1">{ar.label}</span>
                      <span className="text-[10px] text-slate-400 block">{ar.desc}</span>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Reference Image Upload (Optional Image-to-Image) */}
            <div className="pt-3 border-t border-slate-800/80">
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block mb-2">
                Reference Image (Optional Image-to-Image)
              </label>
              
              {referenceImage ? (
                <div className="relative inline-block rounded-xl overflow-hidden border border-cyan-500/40">
                  <img src={referenceImage} alt="Reference" className="w-24 h-24 object-cover" />
                  <button
                    onClick={() => setReferenceImage(null)}
                    className="absolute top-1 right-1 p-1 bg-black/70 hover:bg-black text-white rounded-full"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                </div>
              ) : (
                <label className="flex items-center justify-center gap-2 p-3 rounded-xl border border-dashed border-slate-700 bg-slate-900/50 hover:bg-slate-900 text-slate-400 hover:text-slate-200 cursor-pointer text-xs font-medium transition">
                  <Upload className="w-4 h-4 text-cyan-400" />
                  <span>Upload Reference Image for Guidance</span>
                  <input type="file" accept="image/*" onChange={handleImageUpload} className="hidden" />
                </label>
              )}
            </div>
          </div>

          {/* Primary Submit Button */}
          <button
            id="image-generate-btn"
            onClick={handleGenerate}
            disabled={isGenerating}
            className="w-full py-4 px-6 rounded-2xl bg-gradient-to-r from-indigo-600 via-indigo-500 to-cyan-500 hover:from-indigo-500 hover:to-cyan-400 text-white font-black text-sm sm:text-base tracking-wider shadow-xl shadow-indigo-600/30 transition-all active:scale-[0.99] flex items-center justify-center gap-2 disabled:opacity-60"
          >
            {isGenerating ? (
              <>
                <RefreshCw className="w-5 h-5 text-cyan-300 animate-spin" />
                <span>Synthesizing Photo with Diffusion AI...</span>
              </>
            ) : (
              <>
                <Wand2 className="w-5 h-5 text-cyan-300" />
                <span>Generate 8K Photo (30 Coins)</span>
              </>
            )}
          </button>

        </div>

        {/* Right Column: Output Viewer */}
        <div className="lg:col-span-5 space-y-4">
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg h-full flex flex-col justify-between">
            <div>
              <div className="flex items-center justify-between mb-4">
                <span className="text-xs font-bold text-slate-300 uppercase tracking-wider">
                  Live Canvas Preview
                </span>
                {currentResult && (
                  <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 flex items-center gap-1">
                    <Check className="w-3 h-3 text-emerald-400" /> Photo Ready
                  </span>
                )}
              </div>

              {/* Display Area */}
              <div className="relative aspect-square w-full rounded-2xl overflow-hidden bg-[#090c15] border border-slate-800 flex items-center justify-center group">
                {isGenerating ? (
                  <div className="text-center p-6 space-y-4">
                    <div className="w-16 h-16 rounded-full border-4 border-indigo-500/20 border-t-cyan-400 animate-spin mx-auto" />
                    <p className="text-sm font-bold text-white">Rendering Latent Space...</p>
                    <p className="text-xs text-slate-400">Applying volumetric lighting, shadows & texture details</p>
                  </div>
                ) : currentResult?.outputUrl ? (
                  <>
                    <img
                      src={currentResult.outputUrl}
                      alt={currentResult.prompt}
                      className="w-full h-full object-cover cursor-pointer"
                      onClick={() => setZoomModal(currentResult.outputUrl || null)}
                    />
                    
                    {/* Hover Overlay Controls */}
                    <div className="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-3">
                      <button
                        onClick={() => setZoomModal(currentResult.outputUrl || null)}
                        className="p-3 rounded-xl bg-white/20 hover:bg-white/30 backdrop-blur text-white shadow-lg transition"
                        title="Zoom Image"
                      >
                        <ZoomIn className="w-5 h-5" />
                      </button>
                      <button
                        onClick={() => currentResult?.outputUrl && triggerDownload(currentResult.outputUrl, `future-ai-photo-${Date.now()}.png`)}
                        className="p-3 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white shadow-lg transition"
                        title="Download 8K Photo"
                      >
                        <Download className="w-5 h-5" />
                      </button>
                    </div>
                  </>
                ) : (
                  <div className="text-center p-8 space-y-3">
                    <div className="w-16 h-16 rounded-2xl bg-slate-900 border border-slate-800 flex items-center justify-center text-slate-600 mx-auto">
                      <Sparkles className="w-8 h-8" />
                    </div>
                    <p className="text-sm font-bold text-slate-300">Ready to Create</p>
                    <p className="text-xs text-slate-500 max-w-xs mx-auto">
                      Type your photo prompt on the left and click Send (or press Enter ↵) to synthesize your 8K photo.
                    </p>
                  </div>
                )}
              </div>
            </div>

            {/* Generated photo actions & details */}
            {currentResult && (
              <div className="mt-4 pt-4 border-t border-slate-800 space-y-3">
                <div className="flex items-center justify-between text-xs text-slate-400">
                  <span className="text-cyan-300 font-bold">{currentResult.style}</span>
                  <span>{currentResult.aspectRatio}</span>
                </div>

                <p className="text-xs text-slate-300 line-clamp-2 italic bg-slate-900/80 p-2.5 rounded-xl border border-slate-800/80">
                  "{currentResult.prompt}"
                </p>

                <div className="grid grid-cols-3 gap-2 pt-1">
                  <button
                    id="image-variation-btn"
                    onClick={handleGenerate}
                    disabled={isGenerating}
                    className="py-2 px-2.5 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-700 text-xs font-semibold text-slate-200 flex items-center justify-center gap-1.5 transition"
                    title="Generate another variation"
                  >
                    <RotateCw className="w-3.5 h-3.5 text-cyan-400" />
                    <span>Variation</span>
                  </button>

                  <button
                    id="image-copy-prompt-btn"
                    onClick={handleCopyPrompt}
                    className="py-2 px-2.5 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-700 text-xs font-semibold text-slate-200 flex items-center justify-center gap-1.5 transition"
                  >
                    {copiedPrompt ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5 text-indigo-400" />}
                    <span>{copiedPrompt ? 'Copied' : 'Prompt'}</span>
                  </button>

                  <button
                    id="image-download-action-btn"
                    onClick={() => currentResult.outputUrl && triggerDownload(currentResult.outputUrl, `future-ai-photo-${Date.now()}.png`)}
                    className="py-2 px-2.5 rounded-xl bg-cyan-600 hover:bg-cyan-500 text-white text-xs font-bold flex items-center justify-center gap-1.5 transition shadow-sm"
                  >
                    {downloadSuccess ? <Check className="w-3.5 h-3.5" /> : <Download className="w-3.5 h-3.5" />}
                    <span>{downloadSuccess ? 'Saved' : 'Save'}</span>
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>

      </div>

      {/* Fullscreen Zoom Modal */}
      {zoomModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/90 backdrop-blur-md animate-in fade-in">
          <div className="relative max-w-4xl w-full max-h-[90vh] flex flex-col items-center">
            <button
              onClick={() => setZoomModal(null)}
              className="absolute -top-12 right-0 p-2 text-white hover:text-cyan-400 transition"
            >
              <X className="w-6 h-6" />
            </button>
            <img src={zoomModal} alt="Zoomed" className="max-w-full max-h-[85vh] rounded-2xl object-contain shadow-2xl border border-slate-800" />
            
            <div className="mt-4 flex items-center gap-3">
              <button
                onClick={() => triggerDownload(zoomModal, `future-ai-photo-${Date.now()}.png`)}
                className="px-4 py-2 rounded-xl bg-cyan-600 hover:bg-cyan-500 text-white text-xs font-bold flex items-center gap-2 shadow-lg"
              >
                <Download className="w-4 h-4" />
                <span>Save Full Resolution Photo</span>
              </button>
            </div>
          </div>
        </div>
      )}

    </div>
  );
};
