import React from 'react';
import { 
  Sparkles, 
  Image as ImageIcon, 
  Video, 
  Mic, 
  Code2, 
  Zap, 
  ArrowRight, 
  Flame, 
  Clock, 
  TrendingUp, 
  Coins, 
  Gift, 
  Tv,
  Layers,
  ChevronRight
} from 'lucide-react';
import { GenerationEntity, TemplateItem, UserProfile } from '../types';
import { TEMPLATES_DATA } from '../services/storageService';

interface HomeScreenProps {
  onNavigate: (tab: string, prefill?: any) => void;
  profile: UserProfile;
  recentGenerations: GenerationEntity[];
  onOpenCheckin: () => void;
  onOpenRewardedAd: () => void;
  onOpenBonus: () => void;
}

export const HomeScreen: React.FC<HomeScreenProps> = ({
  onNavigate,
  profile,
  recentGenerations,
  onOpenCheckin,
  onOpenRewardedAd,
  onOpenBonus
}) => {
  const tools = [
    {
      id: 'image',
      title: '8K Photorealistic Studio',
      category: 'AI Image & Texture',
      description: 'Generate high-CTR marketing visuals, concept art, and product photography with 8K fine detail.',
      icon: ImageIcon,
      gradient: 'from-cyan-500/20 via-indigo-500/20 to-purple-500/20',
      border: 'border-cyan-500/30 hover:border-cyan-400',
      iconColor: 'text-cyan-400',
      badge: '30 Coins',
      popular: true
    },
    {
      id: 'video',
      title: 'Cinematic AI Video Studio',
      category: 'Veo Video Diffusion',
      description: 'Render ultra-realistic 60fps cinematic drone movements, hyperlapses, and social reels.',
      icon: Video,
      gradient: 'from-purple-500/20 via-pink-500/20 to-indigo-500/20',
      border: 'border-purple-500/30 hover:border-purple-400',
      iconColor: 'text-purple-400',
      badge: '100 Coins',
      popular: false
    },
    {
      id: 'voice',
      title: 'Multi-Lingual Voice Studio',
      category: 'Natural Audio Synthesis',
      description: 'Studio-grade natural voices in 8+ languages with emotional pitch, narration, and drama.',
      icon: Mic,
      gradient: 'from-emerald-500/20 via-teal-500/20 to-cyan-500/20',
      border: 'border-emerald-500/30 hover:border-emerald-400',
      iconColor: 'text-emerald-400',
      badge: '20 Coins',
      popular: false
    },
    {
      id: 'project',
      title: 'Full-Stack Project Architect',
      category: 'AI Software & Code',
      description: 'Generate complete web applications with interactive state, file trees, and instant live preview.',
      icon: Code2,
      gradient: 'from-amber-500/20 via-orange-500/20 to-indigo-500/20',
      border: 'border-amber-500/30 hover:border-amber-400',
      iconColor: 'text-amber-400',
      badge: '50 Coins',
      popular: true
    }
  ];

  return (
    <div className="space-y-8 pb-16">
      
      {/* Hero Welcome Banner */}
      <div className="relative rounded-3xl overflow-hidden bg-gradient-to-r from-[#121829] via-[#101936] to-[#0d1222] border border-indigo-500/30 p-6 sm:p-10 shadow-xl">
        <div className="absolute -top-32 -right-32 w-80 h-80 bg-indigo-500/20 rounded-full blur-3xl pointer-events-none" />
        <div className="absolute -bottom-32 -left-32 w-80 h-80 bg-cyan-500/15 rounded-full blur-3xl pointer-events-none" />

        <div className="relative z-10 max-w-2xl">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-cyan-500/10 border border-cyan-500/30 text-cyan-300 text-xs font-bold uppercase tracking-wider mb-4">
            <Sparkles className="w-3.5 h-3.5 text-cyan-400" />
            <span>Next-Generation Generative AI Suite</span>
          </div>

          <h1 className="text-3xl sm:text-4xl lg:text-5xl font-black text-white tracking-tight leading-tight mb-3">
            Create Beyond Boundaries with <span className="bg-gradient-to-r from-cyan-400 to-indigo-400 bg-clip-text text-transparent">Future AI</span>
          </h1>

          <p className="text-slate-300 text-sm sm:text-base leading-relaxed mb-6">
            Generate photorealistic 8K imagery, cinematic drone videos, studio vocal synthesis, and complete full-stack web applications in seconds.
          </p>

          {/* Quick AI Photo Generation Input */}
          <div className="mt-5 max-w-xl">
            <form 
              onSubmit={(e) => {
                e.preventDefault();
                const inputEl = (e.currentTarget.elements.namedItem('homePrompt') as HTMLInputElement);
                const val = inputEl?.value?.trim();
                if (val) {
                  onNavigate('image', { prompt: val, autoGenerate: true });
                } else {
                  onNavigate('image');
                }
              }}
              className="relative flex items-center"
            >
              <input
                id="home-quick-prompt-input"
                name="homePrompt"
                type="text"
                placeholder="Type any text to generate photo (e.g. Cyberpunk samurai cat in neon rain)..."
                className="w-full bg-[#090c15]/90 border border-slate-700/80 focus:border-cyan-400 rounded-2xl py-3.5 pl-4 pr-32 text-xs sm:text-sm text-white placeholder-slate-500 shadow-inner focus:outline-none transition"
              />
              <button
                type="submit"
                id="home-quick-generate-btn"
                className="absolute right-2 px-3.5 py-2 rounded-xl bg-gradient-to-r from-indigo-600 to-cyan-500 hover:from-indigo-500 hover:to-cyan-400 text-white font-bold text-xs shadow-md transition flex items-center gap-1.5"
              >
                <Zap className="w-3.5 h-3.5 text-cyan-300" />
                <span>Generate</span>
              </button>
            </form>
          </div>

          {/* Action CTAs */}
          <div className="flex flex-wrap items-center gap-3 mt-4">
            <button
              onClick={() => onNavigate('image')}
              className="px-4 py-2.5 rounded-xl bg-slate-900/80 hover:bg-slate-800 border border-slate-700 text-cyan-300 font-bold text-xs sm:text-sm tracking-wide shadow-md transition-all flex items-center gap-2"
            >
              <ImageIcon className="w-4 h-4 text-cyan-400" />
              Open Image Studio
            </button>

            <button
              onClick={() => onNavigate('templates')}
              className="px-4 py-2.5 rounded-xl bg-slate-900/80 hover:bg-slate-800 border border-slate-700 text-slate-200 font-semibold text-xs sm:text-sm transition-all flex items-center gap-2"
            >
              Browse Creative Templates
              <ArrowRight className="w-4 h-4 text-slate-400" />
            </button>
          </div>
        </div>

        {/* Quick Balance & Streak Cards */}
        <div className="mt-8 pt-6 border-t border-slate-800/80 grid grid-cols-2 sm:grid-cols-4 gap-3">
          <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-3.5">
            <span className="text-[11px] text-slate-400 font-medium block mb-1">Coin Balance</span>
            <div className="flex items-center gap-1.5 text-lg font-black text-amber-400">
              <Coins className="w-4 h-4 text-amber-400" />
              <span>{profile.coinBalance.toLocaleString()}</span>
            </div>
          </div>

          <div 
            onClick={onOpenCheckin}
            className="bg-slate-900/60 border border-slate-800 hover:border-amber-500/40 rounded-2xl p-3.5 cursor-pointer transition"
          >
            <span className="text-[11px] text-slate-400 font-medium block mb-1">Daily Bonus</span>
            <div className="flex items-center gap-1.5 text-sm font-bold text-amber-300">
              <Gift className="w-4 h-4 text-amber-400" />
              <span>Claim Streak</span>
            </div>
          </div>

          <div 
            onClick={onOpenRewardedAd}
            className="bg-slate-900/60 border border-slate-800 hover:border-cyan-500/40 rounded-2xl p-3.5 cursor-pointer transition"
          >
            <span className="text-[11px] text-slate-400 font-medium block mb-1">Watch & Earn</span>
            <div className="flex items-center gap-1.5 text-sm font-bold text-cyan-300">
              <Tv className="w-4 h-4 text-cyan-400" />
              <span>+10 Coins</span>
            </div>
          </div>

          <div 
            onClick={() => onNavigate('wallet')}
            className="bg-slate-900/60 border border-slate-800 hover:border-indigo-500/40 rounded-2xl p-3.5 cursor-pointer transition"
          >
            <span className="text-[11px] text-slate-400 font-medium block mb-1">Store Packages</span>
            <div className="flex items-center gap-1.5 text-sm font-bold text-indigo-300">
              <TrendingUp className="w-4 h-4 text-indigo-400" />
              <span>Top Up</span>
            </div>
          </div>
        </div>
      </div>

      {/* Core Studio Tools Grid */}
      <div>
        <div className="flex items-center justify-between mb-4">
          <div>
            <h2 className="text-xl font-black text-white">Creative AI Studios</h2>
            <p className="text-xs text-slate-400">Select a specialized studio engine to begin generating</p>
          </div>
        </div>

        <div className="grid md:grid-cols-2 gap-4 sm:gap-6">
          {tools.map((tool) => {
            const Icon = tool.icon;
            return (
              <div
                key={tool.id}
                onClick={() => onNavigate(tool.id)}
                className={`relative group bg-[#0e1424]/90 border ${tool.border} rounded-3xl p-6 transition-all duration-200 hover:-translate-y-1 hover:shadow-xl cursor-pointer overflow-hidden flex flex-col justify-between`}
              >
                <div className={`absolute top-0 right-0 w-32 h-32 bg-gradient-to-bl ${tool.gradient} rounded-bl-full pointer-events-none`} />

                <div>
                  <div className="flex items-center justify-between mb-4">
                    <div className={`w-12 h-12 rounded-2xl bg-slate-900 border border-slate-800 flex items-center justify-center ${tool.iconColor} group-hover:scale-110 transition-transform`}>
                      <Icon className="w-6 h-6" />
                    </div>

                    <div className="flex items-center gap-2">
                      {tool.popular && (
                        <span className="px-2.5 py-0.5 rounded-full bg-cyan-500/20 text-cyan-300 border border-cyan-500/30 text-[10px] font-bold uppercase tracking-wider flex items-center gap-1">
                          <Flame className="w-3 h-3 text-cyan-400" /> Popular
                        </span>
                      )}
                      <span className="px-2.5 py-0.5 rounded-full bg-slate-900 text-slate-300 border border-slate-800 text-[11px] font-bold">
                        {tool.badge}
                      </span>
                    </div>
                  </div>

                  <span className="text-[11px] font-bold text-slate-400 uppercase tracking-wider block mb-1">
                    {tool.category}
                  </span>
                  <h3 className="text-xl font-black text-white mb-2 group-hover:text-cyan-300 transition-colors">
                    {tool.title}
                  </h3>
                  <p className="text-slate-300 text-xs sm:text-sm leading-relaxed mb-6">
                    {tool.description}
                  </p>
                </div>

                <div className="pt-4 border-t border-slate-800/80 flex items-center justify-between text-xs font-bold text-indigo-400 group-hover:text-cyan-300 transition-colors">
                  <span>Open Studio</span>
                  <ChevronRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Featured Templates Row */}
      <div>
        <div className="flex items-center justify-between mb-4">
          <div>
            <h2 className="text-xl font-black text-white">Trending Creative Templates</h2>
            <p className="text-xs text-slate-400">High-CTR presets crafted for maximum visual engagement</p>
          </div>
          <button
            onClick={() => onNavigate('templates')}
            className="text-xs font-bold text-cyan-400 hover:text-cyan-300 flex items-center gap-1"
          >
            View All ({TEMPLATES_DATA.length})
            <ChevronRight className="w-3.5 h-3.5" />
          </button>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          {TEMPLATES_DATA.slice(0, 4).map((tmpl) => (
            <div
              key={tmpl.id}
              onClick={() => onNavigate('templates', tmpl)}
              className="bg-[#0e1424] border border-slate-800 hover:border-cyan-500/40 rounded-2xl overflow-hidden group cursor-pointer transition-all hover:-translate-y-0.5"
            >
              <div className="relative aspect-video overflow-hidden bg-slate-900">
                <img 
                  src={tmpl.previewUrl} 
                  alt={tmpl.title}
                  className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300" 
                />
                <span className="absolute top-2 left-2 px-2 py-0.5 rounded-md bg-slate-950/80 backdrop-blur text-white text-[10px] font-bold">
                  {tmpl.category}
                </span>
              </div>
              <div className="p-4">
                <h4 className="font-bold text-sm text-white line-clamp-1 mb-1 group-hover:text-cyan-300 transition-colors">
                  {tmpl.title}
                </h4>
                <p className="text-xs text-slate-400 line-clamp-2 mb-3">
                  {tmpl.description}
                </p>
                <div className="flex items-center justify-between text-[11px] text-cyan-400 font-semibold">
                  <span>{tmpl.style}</span>
                  <span className="text-slate-400">{tmpl.aspectRatio}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Recent Generations Carousel / Strip */}
      {recentGenerations.length > 0 && (
        <div>
          <div className="flex items-center justify-between mb-4">
            <div className="flex items-center gap-2">
              <Clock className="w-4 h-4 text-cyan-400" />
              <h2 className="text-xl font-black text-white">Recent Creations</h2>
            </div>
            <button
              onClick={() => onNavigate('history')}
              className="text-xs font-bold text-cyan-400 hover:text-cyan-300 flex items-center gap-1"
            >
              Open Vault
              <ChevronRight className="w-3.5 h-3.5" />
            </button>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            {recentGenerations.slice(0, 3).map((item) => (
              <div 
                key={item.id}
                onClick={() => onNavigate('history')}
                className="bg-[#0e1424] border border-slate-800 hover:border-indigo-500/40 rounded-2xl p-4 cursor-pointer transition flex items-center gap-3.5"
              >
                {item.outputUrl ? (
                  <img 
                    src={item.outputUrl} 
                    alt={item.prompt} 
                    className="w-14 h-14 rounded-xl object-cover border border-slate-700 shrink-0" 
                  />
                ) : (
                  <div className="w-14 h-14 rounded-xl bg-slate-900 border border-slate-800 flex items-center justify-center text-cyan-400 shrink-0 font-mono text-xs font-bold">
                    {item.type.substring(0, 3)}
                  </div>
                )}
                <div className="min-w-0 flex-1">
                  <span className="text-[10px] font-bold text-indigo-400 uppercase tracking-wider block">
                    {item.type}
                  </span>
                  <p className="text-xs font-bold text-white line-clamp-1">
                    {item.prompt}
                  </p>
                  <span className="text-[10px] text-slate-400">
                    {new Date(item.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

    </div>
  );
};
