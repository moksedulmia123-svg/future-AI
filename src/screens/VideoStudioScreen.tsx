import React, { useState } from 'react';
import { 
  Video, 
  Sparkles, 
  Play, 
  Download, 
  Share2, 
  Upload, 
  X, 
  Coins, 
  RefreshCw, 
  Layers,
  Camera,
  Film
} from 'lucide-react';
import { GenerationEntity } from '../types';
import { enhancePromptWithAi } from '../services/geminiService';

interface VideoStudioScreenProps {
  coinBalance: number;
  onDeductCoins: (amount: number, title: string, reason: string) => boolean;
  onSaveGeneration: (gen: GenerationEntity) => void;
  prefillTemplate?: any;
}

export const VideoStudioScreen: React.FC<VideoStudioScreenProps> = ({
  coinBalance,
  onDeductCoins,
  onSaveGeneration,
  prefillTemplate
}) => {
  const [prompt, setPrompt] = useState(prefillTemplate?.prompt || '');
  const [aspectRatio, setAspectRatio] = useState(prefillTemplate?.aspectRatio || '16:9');
  const [style, setStyle] = useState(prefillTemplate?.style || 'Cinematic');
  const [cameraMotion, setCameraMotion] = useState('Pan Right');
  const [fps, setFps] = useState('60 FPS');
  const [sourceImage, setSourceImage] = useState<string | null>(null);

  const [isEnhancing, setIsEnhancing] = useState(false);
  const [isGenerating, setIsGenerating] = useState(false);
  const [currentResult, setCurrentResult] = useState<GenerationEntity | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const styles = [
    'Cinematic',
    'Drone Aerial',
    'Hyperlapse',
    'Anime Movie',
    'Slow Motion',
    'Cyberpunk City',
    'Nature Wildlife'
  ];

  const cameraMotions = [
    'Pan Right',
    'Pan Left',
    'Slow Zoom In',
    'Slow Zoom Out',
    'Orbit 360',
    'Crane Lift'
  ];

  const sampleVideoUrls = [
    'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4',
    'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4',
    'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4'
  ];

  const handleEnhancePrompt = async () => {
    if (!prompt.trim()) {
      setErrorMsg('Please enter a video prompt to enhance.');
      return;
    }
    if (coinBalance < 5) {
      setErrorMsg('Insufficient AI Coins. Prompt enhancement requires 5 coins.');
      return;
    }

    const deducted = onDeductCoins(5, 'Video Prompt Enhancer ✨', 'Cinematic camera direction & lighting optimization');
    if (!deducted) return;

    setErrorMsg(null);
    setIsEnhancing(true);
    try {
      const enhanced = await enhancePromptWithAi(prompt, 'video');
      setPrompt(enhanced);
    } catch (e) {
      console.error(e);
    } finally {
      setIsEnhancing(false);
    }
  };

  const handleGenerate = async () => {
    if (!prompt.trim()) {
      setErrorMsg('Please describe the video scene or action.');
      return;
    }
    if (coinBalance < 100) {
      setErrorMsg('Insufficient AI Coins. Cinematic video generation requires 100 coins.');
      return;
    }

    const isImgToVid = Boolean(sourceImage);
    const cost = 100;
    const title = isImgToVid ? 'Image to Video Studio' : 'Veo Cinematic Video Generation';
    const reason = `Rendered 60FPS ${style} Video (${cameraMotion})`;

    const deducted = onDeductCoins(cost, title, reason);
    if (!deducted) return;

    setErrorMsg(null);
    setIsGenerating(true);

    try {
      // Simulate rendering time for diffusion pipeline
      await new Promise((r) => setTimeout(r, 2200));

      let hash = 0;
      for (let i = 0; i < prompt.length; i++) hash = (hash << 5) - hash + prompt.charCodeAt(i);
      const selectedVideo = sampleVideoUrls[Math.abs(hash) % sampleVideoUrls.length];

      const newGen: GenerationEntity = {
        id: 'gen_vid_' + Date.now(),
        userId: 'user_default',
        type: isImgToVid ? 'IMAGE_TO_VIDEO' : 'VIDEO',
        prompt,
        model: 'veo-2.0-generate-001',
        status: 'COMPLETED',
        outputUrl: selectedVideo,
        aspectRatio,
        style,
        audioDurationSeconds: 6,
        isFavorite: false,
        createdAt: Date.now()
      };

      setCurrentResult(newGen);
      onSaveGeneration(newGen);
    } catch (err: any) {
      setErrorMsg(err?.message || 'Failed to render video.');
    } finally {
      setIsGenerating(false);
    }
  };

  const handleImageUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = () => {
        setSourceImage(reader.result as string);
      };
      reader.readAsDataURL(file);
    }
  };

  return (
    <div className="space-y-6 pb-16">
      
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <span className="px-2.5 py-0.5 rounded-full bg-purple-500/10 border border-purple-500/20 text-purple-400 text-xs font-bold uppercase tracking-wider">
              Veo Diffusion 2.0
            </span>
            <span className="text-xs text-slate-400">Cinematic 60FPS Video</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-black text-white">
            Cinematic AI Video Studio
          </h1>
        </div>

        <div className="flex items-center gap-2 px-3.5 py-2 rounded-xl bg-slate-900 border border-slate-800 text-xs font-bold text-slate-300">
          <Coins className="w-4 h-4 text-amber-400" />
          <span>Cost: <strong className="text-white">100 Coins</strong> / clip</span>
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
        
        {/* Left Controls */}
        <div className="lg:col-span-7 space-y-6">
          
          {/* Prompt Section */}
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg space-y-4">
            <div className="flex items-center justify-between">
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider">
                Video Motion Prompt
              </label>

              <button
                onClick={handleEnhancePrompt}
                disabled={isEnhancing}
                className="px-3 py-1 rounded-lg bg-purple-500/20 hover:bg-purple-500/30 border border-purple-500/40 text-purple-300 text-xs font-bold transition flex items-center gap-1.5 disabled:opacity-50"
              >
                <Sparkles className="w-3.5 h-3.5 text-purple-400" />
                <span>{isEnhancing ? 'Optimizing...' : 'Cinematic Prompt ✨ (5 coins)'}</span>
              </button>
            </div>

            <textarea
              value={prompt}
              onChange={(e) => setPrompt(e.target.value)}
              placeholder="Describe scene action, lighting, and pacing (e.g. A panoramic drone flyover of emerald misty hills at sunrise, golden light rays piercing clouds, cinematic depth)..."
              rows={4}
              className="w-full bg-[#090c15] border border-slate-800 rounded-2xl p-4 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-purple-500/60 transition resize-none leading-relaxed"
            />

            {/* Image-to-Video Uplink */}
            <div className="pt-3 border-t border-slate-800/80">
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block mb-2">
                Animate Existing Image (Image-to-Video)
              </label>
              
              {sourceImage ? (
                <div className="relative inline-block rounded-xl overflow-hidden border border-purple-500/40">
                  <img src={sourceImage} alt="Animate source" className="w-28 h-20 object-cover" />
                  <button
                    onClick={() => setSourceImage(null)}
                    className="absolute top-1 right-1 p-1 bg-black/70 hover:bg-black text-white rounded-full"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                </div>
              ) : (
                <label className="flex items-center justify-center gap-2 p-3 rounded-xl border border-dashed border-slate-700 bg-slate-900/50 hover:bg-slate-900 text-slate-400 hover:text-slate-200 cursor-pointer text-xs font-medium transition">
                  <Upload className="w-4 h-4 text-purple-400" />
                  <span>Upload Static Image to Animate with Camera Motion</span>
                  <input type="file" accept="image/*" onChange={handleImageUpload} className="hidden" />
                </label>
              )}
            </div>
          </div>

          {/* Camera Motion & Styles */}
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg space-y-4">
            <div>
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block mb-2">
                Camera Motion Path
              </label>
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                {cameraMotions.map((cam) => {
                  const isSelected = cameraMotion === cam;
                  return (
                    <button
                      key={cam}
                      onClick={() => setCameraMotion(cam)}
                      className={`p-2.5 rounded-xl border text-xs font-semibold flex items-center justify-center gap-1.5 transition ${
                        isSelected
                          ? 'bg-purple-600/20 border-purple-400 text-purple-300'
                          : 'bg-[#090c15] border-slate-800 text-slate-400 hover:text-slate-200'
                      }`}
                    >
                      <Camera className="w-3.5 h-3.5" />
                      <span>{cam}</span>
                    </button>
                  );
                })}
              </div>
            </div>

            <div>
              <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block mb-2">
                Cinematic Style
              </label>
              <div className="flex flex-wrap gap-2">
                {styles.map((st) => (
                  <button
                    key={st}
                    onClick={() => setStyle(st)}
                    className={`px-3 py-1.5 rounded-xl border text-xs font-semibold transition ${
                      style === st
                        ? 'bg-indigo-600/20 border-indigo-400 text-indigo-300'
                        : 'bg-[#090c15] border-slate-800 text-slate-400 hover:text-slate-200'
                    }`}
                  >
                    {st}
                  </button>
                ))}
              </div>
            </div>

            {/* Aspect Ratio & Frame Rate */}
            <div className="grid grid-cols-2 gap-4 pt-3 border-t border-slate-800/80">
              <div>
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block mb-1.5">
                  Aspect Ratio
                </label>
                <div className="flex gap-2">
                  {['16:9 (Landscape)', '9:16 (Reel/Story)'].map((ar) => {
                    const val = ar.split(' ')[0];
                    return (
                      <button
                        key={ar}
                        onClick={() => setAspectRatio(val)}
                        className={`flex-1 p-2 rounded-xl border text-xs font-bold text-center transition ${
                          aspectRatio === val
                            ? 'bg-purple-600/20 border-purple-400 text-purple-300'
                            : 'bg-[#090c15] border-slate-800 text-slate-400'
                        }`}
                      >
                        {ar}
                      </button>
                    );
                  })}
                </div>
              </div>

              <div>
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wider block mb-1.5">
                  Frame Rate & Quality
                </label>
                <div className="flex gap-2">
                  {['30 FPS', '60 FPS Ultra'].map((f) => (
                    <button
                      key={f}
                      onClick={() => setFps(f)}
                      className={`flex-1 p-2 rounded-xl border text-xs font-bold text-center transition ${
                        fps === f
                          ? 'bg-purple-600/20 border-purple-400 text-purple-300'
                          : 'bg-[#090c15] border-slate-800 text-slate-400'
                      }`}
                    >
                      {f}
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </div>

          {/* Render Action Button */}
          <button
            onClick={handleGenerate}
            disabled={isGenerating}
            className="w-full py-4 px-6 rounded-2xl bg-gradient-to-r from-purple-600 via-indigo-600 to-pink-600 hover:from-purple-500 text-white font-black text-sm sm:text-base tracking-wider shadow-xl shadow-purple-600/30 transition-all active:scale-[0.99] flex items-center justify-center gap-2 disabled:opacity-60"
          >
            {isGenerating ? (
              <>
                <RefreshCw className="w-5 h-5 text-purple-300 animate-spin" />
                <span>Simulating Fluid Video Diffusion...</span>
              </>
            ) : (
              <>
                <Film className="w-5 h-5 text-purple-300" />
                <span>Render Cinematic Video (100 Coins)</span>
              </>
            )}
          </button>

        </div>

        {/* Right Player Column */}
        <div className="lg:col-span-5 space-y-4">
          <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-5 shadow-lg h-full flex flex-col justify-between">
            <div>
              <div className="flex items-center justify-between mb-4">
                <span className="text-xs font-bold text-slate-300 uppercase tracking-wider">
                  Video Playback Monitor
                </span>
                {currentResult && (
                  <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-purple-500/20 text-purple-300 border border-purple-500/30">
                    60 FPS Video Ready
                  </span>
                )}
              </div>

              {/* Video Player Box */}
              <div className="relative aspect-video w-full rounded-2xl overflow-hidden bg-[#090c15] border border-slate-800 flex items-center justify-center">
                {isGenerating ? (
                  <div className="text-center p-6 space-y-4">
                    <div className="w-16 h-16 rounded-full border-4 border-purple-500/20 border-t-purple-400 animate-spin mx-auto" />
                    <p className="text-sm font-bold text-white">Synthesizing Temporal Motion...</p>
                    <p className="text-xs text-slate-400">Coherence checks & 4K upscaling in progress</p>
                  </div>
                ) : currentResult?.outputUrl ? (
                  <video
                    src={currentResult.outputUrl}
                    controls
                    autoPlay
                    loop
                    className="w-full h-full object-cover"
                  />
                ) : (
                  <div className="text-center p-8 space-y-3">
                    <div className="w-16 h-16 rounded-2xl bg-slate-900 border border-slate-800 flex items-center justify-center text-slate-600 mx-auto">
                      <Film className="w-8 h-8" />
                    </div>
                    <p className="text-sm font-bold text-slate-300">Video Canvas Standby</p>
                    <p className="text-xs text-slate-500 max-w-xs mx-auto">
                      Enter a video prompt and click render to produce ultra-realistic cinematic footage.
                    </p>
                  </div>
                )}
              </div>
            </div>

            {currentResult && (
              <div className="mt-4 pt-4 border-t border-slate-800 space-y-2">
                <p className="text-xs text-slate-300 line-clamp-2 italic">
                  "{currentResult.prompt}"
                </p>
                <div className="flex items-center justify-between text-[11px] text-purple-400 font-semibold">
                  <span>{currentResult.style}</span>
                  <span className="text-slate-400">{cameraMotion} • {fps}</span>
                </div>
              </div>
            )}
          </div>
        </div>

      </div>

    </div>
  );
};
