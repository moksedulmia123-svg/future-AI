import React, { useState, useMemo } from 'react';
import { 
  FolderClock, 
  Search, 
  Heart, 
  Trash2, 
  Download, 
  Eye, 
  Sparkles, 
  X, 
  Filter,
  Image as ImageIcon,
  Video,
  Mic,
  Code2,
  Calendar,
  ArrowUpDown,
  RotateCcw,
  Copy,
  Check,
  CheckCircle2,
  Loader2,
  FileDown
} from 'lucide-react';
import { GenerationEntity, GenerationType } from '../types';

interface HistoryScreenProps {
  generations: GenerationEntity[];
  onToggleFavorite: (id: string) => void;
  onDeleteGeneration: (id: string) => void;
  onReusePrompt: (gen: GenerationEntity) => void;
}

type DateFilterOption = 'ALL' | 'TODAY' | '7_DAYS' | '30_DAYS' | 'CUSTOM';
type SortOption = 'NEWEST' | 'OLDEST';

export const HistoryScreen: React.FC<HistoryScreenProps> = ({
  generations,
  onToggleFavorite,
  onDeleteGeneration,
  onReusePrompt
}) => {
  const [selectedType, setSelectedType] = useState<string>('ALL');
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [onlyFavorites, setOnlyFavorites] = useState<boolean>(false);
  const [dateFilter, setDateFilter] = useState<DateFilterOption>('ALL');
  const [customStartDate, setCustomStartDate] = useState<string>('');
  const [customEndDate, setCustomEndDate] = useState<string>('');
  const [sortOrder, setSortOrder] = useState<SortOption>('NEWEST');
  const [inspectModal, setInspectModal] = useState<GenerationEntity | null>(null);
  const [copiedId, setCopiedId] = useState<string | null>(null);
  const [exportingId, setExportingId] = useState<string | null>(null);
  const [exportedId, setExportedId] = useState<string | null>(null);
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  // Type counts for badges
  const typeCounts = useMemo(() => {
    const counts: Record<string, number> = {
      ALL: generations.length,
      IMAGE: 0,
      VIDEO: 0,
      VOICE: 0,
      PROJECT: 0,
      FAVORITES: 0
    };

    generations.forEach(g => {
      if (g.isFavorite) counts.FAVORITES++;
      if (g.type === 'IMAGE' || g.type === 'IMAGE_EDIT') counts.IMAGE++;
      else if (g.type === 'VIDEO' || g.type === 'IMAGE_TO_VIDEO') counts.VIDEO++;
      else if (g.type === 'VOICE') counts.VOICE++;
      else if (g.type === 'PROJECT') counts.PROJECT++;
    });

    return counts;
  }, [generations]);

  // Filtered and sorted creations
  const filtered = useMemo(() => {
    const now = Date.now();
    const oneDayMs = 24 * 60 * 60 * 1000;
    const startOfToday = new Date();
    startOfToday.setHours(0, 0, 0, 0);

    return generations
      .filter((gen) => {
        // 1. Type filter
        if (selectedType !== 'ALL') {
          if (selectedType === 'IMAGE' && gen.type !== 'IMAGE' && gen.type !== 'IMAGE_EDIT') return false;
          if (selectedType === 'VIDEO' && gen.type !== 'VIDEO' && gen.type !== 'IMAGE_TO_VIDEO') return false;
          if (selectedType === 'VOICE' && gen.type !== 'VOICE') return false;
          if (selectedType === 'PROJECT' && gen.type !== 'PROJECT') return false;
        }

        // 2. Favorites filter
        if (onlyFavorites && !gen.isFavorite) return false;

        // 3. Search query filter (matches prompt, model, style, enhancedPrompt, type)
        if (searchQuery.trim()) {
          const query = searchQuery.toLowerCase().trim();
          const matchesPrompt = gen.prompt.toLowerCase().includes(query);
          const matchesEnhanced = gen.enhancedPrompt?.toLowerCase().includes(query);
          const matchesModel = gen.model?.toLowerCase().includes(query);
          const matchesStyle = gen.style?.toLowerCase().includes(query);
          const matchesType = gen.type.toLowerCase().includes(query);
          if (!matchesPrompt && !matchesEnhanced && !matchesModel && !matchesStyle && !matchesType) {
            return false;
          }
        }

        // 4. Date filter
        if (dateFilter === 'TODAY') {
          if (gen.createdAt < startOfToday.getTime()) return false;
        } else if (dateFilter === '7_DAYS') {
          if (gen.createdAt < now - 7 * oneDayMs) return false;
        } else if (dateFilter === '30_DAYS') {
          if (gen.createdAt < now - 30 * oneDayMs) return false;
        } else if (dateFilter === 'CUSTOM') {
          if (customStartDate) {
            const startTimestamp = new Date(customStartDate).setHours(0, 0, 0, 0);
            if (gen.createdAt < startTimestamp) return false;
          }
          if (customEndDate) {
            const endTimestamp = new Date(customEndDate).setHours(23, 59, 59, 999);
            if (gen.createdAt > endTimestamp) return false;
          }
        }

        return true;
      })
      .sort((a, b) => {
        if (sortOrder === 'NEWEST') {
          return b.createdAt - a.createdAt;
        }
        return a.createdAt - b.createdAt;
      });
  }, [generations, selectedType, onlyFavorites, searchQuery, dateFilter, customStartDate, customEndDate, sortOrder]);

  const hasActiveFilters = selectedType !== 'ALL' || onlyFavorites || searchQuery.trim() !== '' || dateFilter !== 'ALL' || customStartDate !== '' || customEndDate !== '';

  const handleResetFilters = () => {
    setSelectedType('ALL');
    setSearchQuery('');
    setOnlyFavorites(false);
    setDateFilter('ALL');
    setCustomStartDate('');
    setCustomEndDate('');
    setSortOrder('NEWEST');
  };

  const handleCopyPrompt = (id: string, text: string) => {
    navigator.clipboard?.writeText(text);
    setCopiedId(id);
    setTimeout(() => setCopiedId(null), 2000);
  };

  // Helper to trigger download from Blob or URL
  const triggerBrowserDownload = (blobOrUrl: Blob | string, filename: string) => {
    const isBlob = blobOrUrl instanceof Blob;
    const url = isBlob ? URL.createObjectURL(blobOrUrl) : blobOrUrl;
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    if (isBlob) {
      setTimeout(() => URL.revokeObjectURL(url), 5000);
    }
  };

  // Comprehensive Export Handler for Local Device Saving
  const handleExport = async (item: GenerationEntity, e?: React.MouseEvent) => {
    if (e) e.stopPropagation();
    setExportingId(item.id);

    try {
      // Create clean file slug from prompt
      const promptSlug = item.prompt
        .toLowerCase()
        .replace(/[^a-z0-9]+/g, '-')
        .slice(0, 32)
        .replace(/^-|-$/g, '') || 'output';

      const typeSlug = item.type.toLowerCase().replace('_', '-');
      const timestamp = item.createdAt || Date.now();

      if (item.type === 'PROJECT') {
        // Export project code bundle as JSON
        const projectData = {
          title: `Future AI Project - ${item.prompt}`,
          generatedAt: new Date(timestamp).toISOString(),
          type: item.type,
          model: item.model,
          prompt: item.prompt,
          content: item.projectJson ? JSON.parse(item.projectJson) : item.outputUrl || item.metadataJson || ''
        };
        const blob = new Blob([JSON.stringify(projectData, null, 2)], { type: 'application/json' });
        triggerBrowserDownload(blob, `future-ai-${typeSlug}-${promptSlug}-${timestamp}.json`);
      } else if (item.outputUrl) {
        const fileExtension = item.type === 'VIDEO' || item.type === 'IMAGE_TO_VIDEO' 
          ? 'mp4' 
          : item.type === 'VOICE' 
          ? 'mp3' 
          : 'png';

        const filename = `future-ai-${typeSlug}-${promptSlug}-${timestamp}.${fileExtension}`;

        if (item.outputUrl.startsWith('data:')) {
          // Base64 Data URI
          triggerBrowserDownload(item.outputUrl, filename);
        } else {
          // Fetch remote asset to guarantee local device download without navigation
          try {
            const response = await fetch(item.outputUrl);
            if (response.ok) {
              const blob = await response.blob();
              triggerBrowserDownload(blob, filename);
            } else {
              triggerBrowserDownload(item.outputUrl, filename);
            }
          } catch {
            // Fallback for CORS restricted origins
            triggerBrowserDownload(item.outputUrl, filename);
          }
        }
      }

      setExportedId(item.id);
      setToastMessage(`Saved "${promptSlug}" to your device!`);
      setTimeout(() => {
        setExportedId(null);
        setToastMessage(null);
      }, 3500);
    } catch (err) {
      console.error('Export failed:', err);
    } finally {
      setExportingId(null);
    }
  };

  const getTypeIcon = (type: GenerationType) => {
    switch (type) {
      case 'IMAGE':
      case 'IMAGE_EDIT':
        return ImageIcon;
      case 'VIDEO':
      case 'IMAGE_TO_VIDEO':
        return Video;
      case 'VOICE':
        return Mic;
      case 'PROJECT':
        return Code2;
      default:
        return Sparkles;
    }
  };

  const formatDateTime = (timestamp: number) => {
    const date = new Date(timestamp);
    const now = new Date();
    const isToday = date.toDateString() === now.toDateString();
    
    if (isToday) {
      return `Today at ${date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;
    }
    return date.toLocaleDateString([], { month: 'short', day: 'numeric', year: 'numeric', hour: '2-digit', minute: '2-digit' });
  };

  return (
    <div className="space-y-6 pb-16">
      
      {/* Toast Notification */}
      {toastMessage && (
        <div className="fixed bottom-6 right-6 z-50 p-4 rounded-2xl bg-[#0e1424] border border-emerald-500/60 text-emerald-300 text-xs font-bold shadow-2xl flex items-center gap-2.5 animate-in slide-in-from-bottom-3">
          <CheckCircle2 className="w-5 h-5 text-emerald-400 shrink-0" />
          <span>{toastMessage}</span>
        </div>
      )}

      {/* Header */}
      <div className="pb-4 border-b border-slate-800 flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <span className="px-2.5 py-0.5 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-indigo-400 text-xs font-bold uppercase tracking-wider">
              Secure Vault
            </span>
            <span className="text-xs text-slate-400">Total {generations.length} Creations</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-black text-white">
            Generation Vault & Archives
          </h1>
        </div>

        {/* Header Action Controls */}
        <div className="flex items-center gap-2.5">
          {hasActiveFilters && (
            <button
              id="history-reset-filters-btn"
              onClick={handleResetFilters}
              className="px-3 py-2 rounded-xl bg-slate-800/80 hover:bg-slate-800 text-xs font-semibold text-slate-300 hover:text-white flex items-center gap-1.5 transition border border-slate-700/60"
              title="Reset all search and filter settings"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              <span>Reset Filters</span>
            </button>
          )}

          {/* Favorite toggle */}
          <button
            id="history-favorites-filter-btn"
            onClick={() => setOnlyFavorites(!onlyFavorites)}
            className={`px-3.5 py-2 rounded-xl border text-xs font-bold flex items-center gap-2 transition ${
              onlyFavorites
                ? 'bg-rose-500/20 border-rose-400 text-rose-300 shadow-sm shadow-rose-500/10'
                : 'bg-slate-900 border-slate-800 text-slate-400 hover:text-slate-200'
            }`}
          >
            <Heart className={`w-4 h-4 ${onlyFavorites ? 'fill-current text-rose-400' : ''}`} />
            <span>Favorites ({typeCounts.FAVORITES})</span>
          </button>
        </div>
      </div>

      {/* Filter & Search Dashboard */}
      <div className="bg-[#0e1424] border border-slate-800/90 rounded-3xl p-5 space-y-4 shadow-xl">
        
        {/* Row 1: Search Bar & Sort Order */}
        <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3">
          {/* Search Input */}
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-slate-400 absolute left-4 top-1/2 -translate-y-1/2" />
            <input
              id="history-search-input"
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search by prompt, keyword, model, or style..."
              className="w-full bg-[#090c15] border border-slate-800 rounded-2xl pl-11 pr-10 py-3 text-xs sm:text-sm text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500/60 transition"
            />
            {searchQuery && (
              <button
                onClick={() => setSearchQuery('')}
                className="absolute right-3.5 top-1/2 -translate-y-1/2 p-1 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800"
                title="Clear search"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            )}
          </div>

          {/* Sort Selector */}
          <div className="flex items-center gap-2 bg-[#090c15] border border-slate-800 rounded-2xl px-3 py-2">
            <ArrowUpDown className="w-4 h-4 text-slate-400 shrink-0" />
            <span className="text-xs text-slate-400 font-medium whitespace-nowrap">Sort:</span>
            <select
              id="history-sort-select"
              value={sortOrder}
              onChange={(e) => setSortOrder(e.target.value as SortOption)}
              className="bg-transparent text-xs font-bold text-white focus:outline-none cursor-pointer pr-1"
            >
              <option value="NEWEST" className="bg-slate-900 text-white">Newest First</option>
              <option value="OLDEST" className="bg-slate-900 text-white">Oldest First</option>
            </select>
          </div>
        </div>

        {/* Row 2: Type Filter Buttons */}
        <div className="space-y-2 pt-1 border-t border-slate-800/60">
          <div className="flex items-center gap-2">
            <Filter className="w-3.5 h-3.5 text-indigo-400" />
            <span className="text-xs font-bold text-slate-300 uppercase tracking-wider">Filter by Type:</span>
          </div>

          <div className="flex flex-wrap gap-2">
            {[
              { id: 'ALL', label: 'All Outputs', icon: Sparkles, count: typeCounts.ALL },
              { id: 'IMAGE', label: 'Images', icon: ImageIcon, count: typeCounts.IMAGE },
              { id: 'VIDEO', label: 'Videos', icon: Video, count: typeCounts.VIDEO },
              { id: 'VOICE', label: 'Voice Audio', icon: Mic, count: typeCounts.VOICE },
              { id: 'PROJECT', label: 'Projects', icon: Code2, count: typeCounts.PROJECT }
            ].map((t) => {
              const Icon = t.icon;
              const isSelected = selectedType === t.id;
              return (
                <button
                  key={t.id}
                  id={`history-filter-type-${t.id.toLowerCase()}`}
                  onClick={() => setSelectedType(t.id)}
                  className={`px-3.5 py-2 rounded-xl border text-xs font-semibold flex items-center gap-2 transition ${
                    isSelected
                      ? 'bg-indigo-600 border-indigo-500 text-white shadow-md shadow-indigo-600/30'
                      : 'bg-[#090c15] border-slate-800 text-slate-400 hover:text-slate-200 hover:border-slate-700'
                  }`}
                >
                  <Icon className={`w-3.5 h-3.5 ${isSelected ? 'text-white' : 'text-indigo-400'}`} />
                  <span>{t.label}</span>
                  <span className={`px-1.5 py-0.2 rounded-full text-[10px] font-bold ${
                    isSelected ? 'bg-indigo-800/80 text-white' : 'bg-slate-800 text-slate-400'
                  }`}>
                    {t.count}
                  </span>
                </button>
              );
            })}
          </div>
        </div>

        {/* Row 3: Date Filter Controls */}
        <div className="space-y-2 pt-2 border-t border-slate-800/60">
          <div className="flex items-center gap-2">
            <Calendar className="w-3.5 h-3.5 text-cyan-400" />
            <span className="text-xs font-bold text-slate-300 uppercase tracking-wider">Filter by Date:</span>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            {[
              { id: 'ALL', label: 'All Time' },
              { id: 'TODAY', label: 'Today' },
              { id: '7_DAYS', label: 'Last 7 Days' },
              { id: '30_DAYS', label: 'Last 30 Days' },
              { id: 'CUSTOM', label: 'Custom Range' }
            ].map((d) => (
              <button
                key={d.id}
                id={`history-date-filter-${d.id.toLowerCase()}`}
                onClick={() => setDateFilter(d.id as DateFilterOption)}
                className={`px-3 py-1.5 rounded-xl border text-xs font-semibold transition ${
                  dateFilter === d.id
                    ? 'bg-cyan-600/20 border-cyan-500 text-cyan-300'
                    : 'bg-[#090c15] border-slate-800 text-slate-400 hover:text-slate-200'
                }`}
              >
                {d.label}
              </button>
            ))}
          </div>

          {/* Custom Date Range Picker */}
          {dateFilter === 'CUSTOM' && (
            <div className="flex flex-wrap items-center gap-3 pt-2 bg-[#090c15] border border-slate-800/80 rounded-2xl p-3 animate-in fade-in">
              <div className="flex items-center gap-2">
                <span className="text-xs text-slate-400">From:</span>
                <input
                  type="date"
                  value={customStartDate}
                  onChange={(e) => setCustomStartDate(e.target.value)}
                  className="bg-slate-900 border border-slate-700 rounded-xl px-3 py-1.5 text-xs text-white focus:outline-none focus:border-cyan-500"
                />
              </div>

              <div className="flex items-center gap-2">
                <span className="text-xs text-slate-400">To:</span>
                <input
                  type="date"
                  value={customEndDate}
                  onChange={(e) => setCustomEndDate(e.target.value)}
                  className="bg-slate-900 border border-slate-700 rounded-xl px-3 py-1.5 text-xs text-white focus:outline-none focus:border-cyan-500"
                />
              </div>

              {(customStartDate || customEndDate) && (
                <button
                  onClick={() => {
                    setCustomStartDate('');
                    setCustomEndDate('');
                  }}
                  className="text-xs text-rose-400 hover:underline ml-auto"
                >
                  Clear dates
                </button>
              )}
            </div>
          )}
        </div>

        {/* Results summary bar */}
        <div className="pt-2 border-t border-slate-800/40 flex items-center justify-between text-xs text-slate-400">
          <div>
            Showing <strong className="text-white">{filtered.length}</strong> of{' '}
            <strong className="text-slate-300">{generations.length}</strong> creations
            {hasActiveFilters && <span className="ml-1 text-indigo-400">(Filtered)</span>}
          </div>

          {hasActiveFilters && (
            <button
              onClick={handleResetFilters}
              className="text-indigo-400 hover:text-indigo-300 underline font-medium"
            >
              Clear all filters
            </button>
          )}
        </div>

      </div>

      {/* Grid */}
      {filtered.length > 0 ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          {filtered.map((item) => {
            const Icon = getTypeIcon(item.type);
            const isImage = item.type === 'IMAGE' || item.type === 'IMAGE_EDIT';
            const isVideo = item.type === 'VIDEO' || item.type === 'IMAGE_TO_VIDEO';
            const isVoice = item.type === 'VOICE';
            const isProject = item.type === 'PROJECT';

            const isCurrentExporting = exportingId === item.id;
            const isCurrentExported = exportedId === item.id;

            return (
              <div
                key={item.id}
                id={`history-item-card-${item.id}`}
                className="bg-[#0e1424] border border-slate-800 hover:border-indigo-500/40 rounded-3xl overflow-hidden group flex flex-col justify-between shadow-lg transition-all"
              >
                <div>
                  {/* Thumbnail Preview */}
                  <div 
                    onClick={() => setInspectModal(item)}
                    className="relative aspect-video overflow-hidden bg-slate-900 cursor-pointer flex items-center justify-center"
                  >
                    {item.outputUrl && isImage ? (
                      <img 
                        src={item.outputUrl} 
                        alt={item.prompt} 
                        className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300" 
                      />
                    ) : item.outputUrl && isVideo ? (
                      <video src={item.outputUrl} className="w-full h-full object-cover" />
                    ) : isVoice ? (
                      <div className="text-center p-6 w-full flex flex-col items-center justify-center bg-gradient-to-br from-indigo-950/40 to-slate-900">
                        <div className="w-12 h-12 rounded-2xl bg-indigo-500/20 border border-indigo-500/30 flex items-center justify-center text-indigo-400 mb-2">
                          <Mic className="w-6 h-6" />
                        </div>
                        <span className="text-xs font-bold text-slate-200">Neural Speech Track</span>
                        <span className="text-[11px] text-slate-400 mt-1 font-mono">{item.audioDurationSeconds || 5}s audio</span>
                      </div>
                    ) : isProject ? (
                      <div className="text-center p-6 w-full flex flex-col items-center justify-center bg-gradient-to-br from-emerald-950/30 to-slate-900">
                        <div className="w-12 h-12 rounded-2xl bg-emerald-500/20 border border-emerald-500/30 flex items-center justify-center text-emerald-400 mb-2">
                          <Code2 className="w-6 h-6" />
                        </div>
                        <span className="text-xs font-bold text-slate-200">Full-Stack Application</span>
                        <span className="text-[11px] text-slate-400 mt-1">Multi-file codebase</span>
                      </div>
                    ) : (
                      <div className="text-center p-4">
                        <Icon className="w-10 h-10 text-indigo-400 mx-auto mb-2" />
                        <span className="text-xs font-bold text-slate-300 uppercase">{item.type}</span>
                      </div>
                    )}

                    <div className="absolute top-3 left-3 flex items-center gap-1.5">
                      <span className="px-2.5 py-0.5 rounded-lg bg-slate-950/85 backdrop-blur text-white text-[10px] font-bold border border-slate-700/50">
                        {item.type.replace('_', ' ')}
                      </span>
                      {item.aspectRatio && (
                        <span className="px-2 py-0.5 rounded-lg bg-slate-950/85 backdrop-blur text-slate-300 text-[10px] font-medium border border-slate-700/50">
                          {item.aspectRatio}
                        </span>
                      )}
                    </div>

                    {/* Top right buttons: Export & Favorite */}
                    <div className="absolute top-3 right-3 flex items-center gap-1.5">
                      <button
                        id={`history-quick-export-${item.id}`}
                        onClick={(e) => handleExport(item, e)}
                        disabled={isCurrentExporting}
                        className="p-2 rounded-xl bg-black/75 hover:bg-black text-white hover:text-cyan-300 transition border border-white/10 flex items-center justify-center"
                        title="Export to local device"
                      >
                        {isCurrentExporting ? (
                          <Loader2 className="w-4 h-4 animate-spin text-cyan-400" />
                        ) : isCurrentExported ? (
                          <Check className="w-4 h-4 text-emerald-400" />
                        ) : (
                          <Download className="w-4 h-4" />
                        )}
                      </button>

                      <button
                        id={`history-favorite-${item.id}`}
                        onClick={(e) => {
                          e.stopPropagation();
                          onToggleFavorite(item.id);
                        }}
                        className="p-2 rounded-xl bg-black/75 hover:bg-black text-white transition border border-white/10"
                        title={item.isFavorite ? 'Remove from favorites' : 'Add to favorites'}
                      >
                        <Heart className={`w-4 h-4 ${item.isFavorite ? 'fill-rose-500 text-rose-500' : 'text-white'}`} />
                      </button>
                    </div>
                  </div>

                  {/* Body */}
                  <div className="p-5 space-y-2">
                    <p className="text-xs font-bold text-white line-clamp-2 leading-relaxed">
                      {item.prompt}
                    </p>

                    <div className="flex items-center justify-between text-[11px] text-slate-400 pt-2.5 border-t border-slate-800/80">
                      <span className="truncate max-w-[140px] text-indigo-300/90 font-medium">
                        {item.style || item.model}
                      </span>
                      <span className="text-slate-400 whitespace-nowrap">
                        {formatDateTime(item.createdAt)}
                      </span>
                    </div>
                  </div>
                </div>

                {/* Footer Actions */}
                <div className="p-5 pt-0 flex flex-wrap items-center justify-between gap-2">
                  <button
                    id={`history-inspect-btn-${item.id}`}
                    onClick={() => setInspectModal(item)}
                    className="py-2 px-3 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-800 text-xs font-bold text-slate-200 transition flex items-center justify-center gap-1.5"
                  >
                    <Eye className="w-3.5 h-3.5" />
                    <span>Inspect</span>
                  </button>

                  {/* Explicit Export Button on Individual Item Card */}
                  <button
                    id={`history-export-btn-${item.id}`}
                    onClick={(e) => handleExport(item, e)}
                    disabled={isCurrentExporting}
                    className={`py-2 px-3 rounded-xl border text-xs font-bold transition flex items-center justify-center gap-1.5 ${
                      isCurrentExported
                        ? 'bg-emerald-500/20 border-emerald-500/40 text-emerald-300'
                        : isCurrentExporting
                        ? 'bg-cyan-500/20 border-cyan-500/40 text-cyan-300'
                        : 'bg-cyan-500/10 hover:bg-cyan-500/20 border-cyan-500/30 text-cyan-300 hover:border-cyan-500/50'
                    }`}
                    title="Export file to your local computer or device"
                  >
                    {isCurrentExporting ? (
                      <>
                        <Loader2 className="w-3.5 h-3.5 animate-spin" />
                        <span>Saving...</span>
                      </>
                    ) : isCurrentExported ? (
                      <>
                        <Check className="w-3.5 h-3.5 text-emerald-400" />
                        <span>Exported</span>
                      </>
                    ) : (
                      <>
                        <Download className="w-3.5 h-3.5 text-cyan-400" />
                        <span>Export</span>
                      </>
                    )}
                  </button>

                  <button
                    id={`history-copy-btn-${item.id}`}
                    onClick={() => handleCopyPrompt(item.id, item.prompt)}
                    className="p-2 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-800 text-slate-300 hover:text-white transition"
                    title="Copy Prompt"
                  >
                    {copiedId === item.id ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
                  </button>

                  <button
                    id={`history-remix-btn-${item.id}`}
                    onClick={() => onReusePrompt(item)}
                    className="py-2 px-2.5 rounded-xl bg-indigo-600/20 hover:bg-indigo-600/30 border border-indigo-500/40 text-indigo-300 text-xs font-bold transition"
                    title="Reuse Prompt in Studio"
                  >
                    Remix
                  </button>

                  <button
                    id={`history-delete-btn-${item.id}`}
                    onClick={() => onDeleteGeneration(item.id)}
                    className="p-2 rounded-xl bg-rose-500/10 hover:bg-rose-500/20 border border-rose-500/30 text-rose-400 transition"
                    title="Delete item"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                  </button>
                </div>

              </div>
            );
          })}
        </div>
      ) : (
        <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-12 text-center space-y-4">
          <FolderClock className="w-12 h-12 text-slate-600 mx-auto" />
          <div>
            <h3 className="text-base font-bold text-white mb-1">No creations found</h3>
            <p className="text-xs text-slate-400 max-w-sm mx-auto">
              {hasActiveFilters 
                ? 'No creations match your active search and filter criteria. Try adjusting or clearing your filters.'
                : onlyFavorites 
                ? 'You have not favorited any creations yet.' 
                : 'Generate images, videos, voices, or projects to populate your vault.'}
            </p>
          </div>
          {hasActiveFilters && (
            <button
              onClick={handleResetFilters}
              className="px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-bold transition shadow-md"
            >
              Clear All Filters
            </button>
          )}
        </div>
      )}

      {/* Inspect Modal */}
      {inspectModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/85 backdrop-blur-sm animate-in fade-in">
          <div className="w-full max-w-2xl bg-[#0f1424] border border-indigo-500/40 rounded-3xl p-6 relative max-h-[90vh] overflow-y-auto space-y-4">
            <button
              id="history-inspect-close-btn"
              onClick={() => setInspectModal(null)}
              className="absolute top-4 right-4 p-2 rounded-xl bg-slate-800 text-slate-400 hover:text-white"
            >
              <X className="w-4 h-4" />
            </button>

            <div className="flex flex-wrap items-center gap-2">
              <span className="px-2.5 py-0.5 rounded-full bg-indigo-500/20 text-indigo-300 text-xs font-bold uppercase">
                {inspectModal.type.replace('_', ' ')}
              </span>
              <span className="text-xs text-slate-400">{inspectModal.model}</span>
              <span className="text-xs text-slate-500">•</span>
              <span className="text-xs text-slate-400">{formatDateTime(inspectModal.createdAt)}</span>
            </div>

            {inspectModal.outputUrl && (inspectModal.type === 'IMAGE' || inspectModal.type === 'IMAGE_EDIT') && (
              <img src={inspectModal.outputUrl} alt="Preview" className="w-full max-h-96 object-contain rounded-2xl border border-slate-800 bg-black" />
            )}

            {inspectModal.outputUrl && (inspectModal.type === 'VIDEO' || inspectModal.type === 'IMAGE_TO_VIDEO') && (
              <video src={inspectModal.outputUrl} controls autoPlay className="w-full max-h-96 rounded-2xl border border-slate-800" />
            )}

            {inspectModal.type === 'VOICE' && (
              <div className="p-6 rounded-2xl bg-indigo-950/30 border border-indigo-500/30 text-center space-y-3">
                <Mic className="w-10 h-10 text-indigo-400 mx-auto" />
                <h4 className="text-sm font-bold text-white">Generated Voice Master Audio</h4>
                {inspectModal.outputUrl && (
                  <audio controls className="w-full mt-2" src={inspectModal.outputUrl} />
                )}
              </div>
            )}

            <div className="bg-slate-900 p-4 rounded-2xl border border-slate-800 space-y-2">
              <div className="flex items-center justify-between">
                <span className="text-[11px] font-bold text-slate-400 uppercase tracking-wider block">Prompt</span>
                <button
                  id="history-inspect-copy-prompt"
                  onClick={() => handleCopyPrompt(inspectModal.id, inspectModal.prompt)}
                  className="text-xs text-indigo-400 hover:text-indigo-300 flex items-center gap-1"
                >
                  {copiedId === inspectModal.id ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
                  <span>{copiedId === inspectModal.id ? 'Copied' : 'Copy'}</span>
                </button>
              </div>
              <p className="text-xs text-slate-200 leading-relaxed font-mono">{inspectModal.prompt}</p>
            </div>

            {inspectModal.enhancedPrompt && (
              <div className="bg-indigo-950/20 p-4 rounded-2xl border border-indigo-500/30 space-y-2">
                <span className="text-[11px] font-bold text-indigo-300 uppercase tracking-wider block">Enhanced Prompt</span>
                <p className="text-xs text-slate-300 leading-relaxed font-mono">{inspectModal.enhancedPrompt}</p>
              </div>
            )}

            <div className="flex flex-wrap justify-between items-center gap-3 pt-2">
              <button
                id="history-inspect-export-btn"
                onClick={(e) => handleExport(inspectModal, e)}
                disabled={exportingId === inspectModal.id}
                className="px-4 py-2.5 rounded-xl bg-cyan-600 hover:bg-cyan-500 text-white text-xs font-bold flex items-center gap-2 transition shadow-md"
              >
                {exportingId === inspectModal.id ? (
                  <>
                    <Loader2 className="w-4 h-4 animate-spin" />
                    <span>Saving to Device...</span>
                  </>
                ) : exportedId === inspectModal.id ? (
                  <>
                    <CheckCircle2 className="w-4 h-4 text-emerald-300" />
                    <span>Exported Successfully!</span>
                  </>
                ) : (
                  <>
                    <FileDown className="w-4 h-4" />
                    <span>Export to Device</span>
                  </>
                )}
              </button>

              <button
                id="history-inspect-remix-btn"
                onClick={() => {
                  onReusePrompt(inspectModal);
                  setInspectModal(null);
                }}
                className="px-4 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-bold transition ml-auto"
              >
                Remix in Studio
              </button>
            </div>
          </div>
        </div>
      )}

    </div>
  );
};
