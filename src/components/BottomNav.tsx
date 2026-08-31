import React from 'react';
import { 
  Home, 
  Image as ImageIcon, 
  Video, 
  Mic, 
  Code2, 
  Sparkles, 
  FolderClock,
  Wallet
} from 'lucide-react';

interface BottomNavProps {
  currentTab: string;
  setCurrentTab: (tab: string) => void;
}

export const BottomNav: React.FC<BottomNavProps> = ({ currentTab, setCurrentTab }) => {
  const navItems = [
    { id: 'home', label: 'Hub', icon: Home },
    { id: 'image', label: 'Image', icon: ImageIcon },
    { id: 'video', label: 'Video', icon: Video },
    { id: 'voice', label: 'Voice', icon: Mic },
    { id: 'project', label: 'Code', icon: Code2 },
    { id: 'templates', label: 'Templates', icon: Sparkles },
    { id: 'history', label: 'Vault', icon: FolderClock },
    { id: 'wallet', label: 'Wallet', icon: Wallet },
  ];

  return (
    <nav className="lg:hidden fixed bottom-0 left-0 right-0 z-40 bg-[#090c15]/95 backdrop-blur-lg border-t border-slate-800/80 px-2 py-1.5 flex items-center justify-around">
      {navItems.map((item) => {
        const Icon = item.icon;
        const isActive = currentTab === item.id;
        return (
          <button
            key={item.id}
            onClick={() => setCurrentTab(item.id)}
            className={`flex flex-col items-center justify-center py-1 px-1.5 rounded-lg transition-all ${
              isActive 
                ? 'text-cyan-400 font-bold scale-105' 
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <div className={`p-1 rounded-md ${isActive ? 'bg-cyan-500/10' : ''}`}>
              <Icon className="w-4 h-4" />
            </div>
            <span className="text-[10px] mt-0.5 tracking-tight">{item.label}</span>
          </button>
        );
      })}
    </nav>
  );
};
