import React, { useState } from 'react';
import { 
  Sparkles, 
  Search, 
  Filter, 
  ArrowRight, 
  Layers, 
  Tag,
  Flame,
  Check
} from 'lucide-react';
import { TemplateItem } from '../types';
import { TEMPLATES_DATA } from '../services/storageService';

interface TemplatesScreenProps {
  onUseTemplate: (template: TemplateItem) => void;
}

export const TemplatesScreen: React.FC<TemplatesScreenProps> = ({ onUseTemplate }) => {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('All');

  const categories = [
    'All',
    'YouTube Thumbnail',
    'Product Photography',
    'Cinematic Video',
    'Movie Poster',
    'Food Advertisement',
    'Full Stack Website',
    'Fashion',
    'Short/Reel'
  ];

  const filteredTemplates = TEMPLATES_DATA.filter((item) => {
    const matchesCat = selectedCategory === 'All' || item.category === selectedCategory;
    const matchesSearch = 
      item.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
      item.description.toLowerCase().includes(searchQuery.toLowerCase()) ||
      item.tags.some(t => t.toLowerCase().includes(searchQuery.toLowerCase()));
    return matchesCat && matchesSearch;
  });

  return (
    <div className="space-y-6 pb-16">
      
      {/* Header */}
      <div className="pb-4 border-b border-slate-800">
        <div className="flex items-center gap-2 mb-1">
          <span className="px-2.5 py-0.5 rounded-full bg-cyan-500/10 border border-cyan-500/20 text-cyan-400 text-xs font-bold uppercase tracking-wider">
            High-CTR Library
          </span>
          <span className="text-xs text-slate-400">Viral Presets & Frameworks</span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-black text-white">
          Creative AI Templates
        </h1>
        <p className="text-xs sm:text-sm text-slate-400 mt-1">
          Select any tested template to instantly populate prompts, style tags, aspect ratios, and studio pipelines.
        </p>
      </div>

      {/* Search & Categories */}
      <div className="space-y-3">
        <div className="relative">
          <Search className="w-4 h-4 text-slate-400 absolute left-4 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search templates by style, platform, or keyword (e.g. YouTube, Watch, Drone, Cyberpunk)..."
            className="w-full bg-[#0e1424] border border-slate-800 rounded-2xl pl-11 pr-4 py-3 text-xs sm:text-sm text-white placeholder-slate-500 focus:outline-none focus:border-cyan-500/60 transition"
          />
        </div>

        <div className="flex flex-wrap gap-2">
          {categories.map((cat) => (
            <button
              key={cat}
              onClick={() => setSelectedCategory(cat)}
              className={`px-3.5 py-1.5 rounded-xl border text-xs font-semibold transition ${
                selectedCategory === cat
                  ? 'bg-indigo-600 border-indigo-500 text-white shadow-md'
                  : 'bg-[#0e1424] border-slate-800 text-slate-400 hover:text-slate-200'
              }`}
            >
              {cat}
            </button>
          ))}
        </div>
      </div>

      {/* Templates Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {filteredTemplates.map((template) => (
          <div
            key={template.id}
            className="bg-[#0e1424] border border-slate-800 hover:border-cyan-500/40 rounded-3xl overflow-hidden group flex flex-col justify-between shadow-lg transition-all duration-200 hover:-translate-y-1"
          >
            <div>
              {/* Media Preview */}
              <div className="relative aspect-video overflow-hidden bg-slate-900">
                <img 
                  src={template.previewUrl} 
                  alt={template.title}
                  className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300" 
                />
                
                <span className="absolute top-3 left-3 px-2.5 py-1 rounded-lg bg-slate-950/80 backdrop-blur text-white text-[11px] font-bold border border-slate-800">
                  {template.category}
                </span>

                <span className="absolute top-3 right-3 px-2.5 py-1 rounded-lg bg-indigo-600/90 backdrop-blur text-white text-[10px] font-bold uppercase tracking-wider">
                  {template.type}
                </span>
              </div>

              {/* Body */}
              <div className="p-5 space-y-3">
                <h3 className="font-black text-base text-white group-hover:text-cyan-300 transition-colors">
                  {template.title}
                </h3>
                
                <p className="text-xs text-slate-300 leading-relaxed">
                  {template.description}
                </p>

                {/* Tags */}
                <div className="flex flex-wrap gap-1.5 pt-1">
                  {template.tags.map((tag) => (
                    <span
                      key={tag}
                      className="px-2 py-0.5 rounded-md bg-slate-900 border border-slate-800 text-[10px] font-medium text-slate-400"
                    >
                      #{tag}
                    </span>
                  ))}
                </div>
              </div>
            </div>

            {/* Action Footer */}
            <div className="p-5 pt-0">
              <button
                onClick={() => onUseTemplate(template)}
                className="w-full py-3 px-4 rounded-xl bg-gradient-to-r from-indigo-600 to-cyan-600 hover:from-indigo-500 hover:to-cyan-500 text-white font-bold text-xs shadow-md transition flex items-center justify-center gap-2"
              >
                <span>Use This Template</span>
                <ArrowRight className="w-3.5 h-3.5" />
              </button>
            </div>

          </div>
        ))}
      </div>

    </div>
  );
};
