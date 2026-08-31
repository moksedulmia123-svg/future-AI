import React, { useState, useEffect } from 'react';
import { Navbar } from './components/Navbar';
import { BottomNav } from './components/BottomNav';
import { WelcomeModal } from './components/WelcomeModal';
import { DailyCheckinModal } from './components/DailyCheckinModal';
import { RewardedAdModal } from './components/RewardedAdModal';

import { HomeScreen } from './screens/HomeScreen';
import { ImageStudioScreen } from './screens/ImageStudioScreen';
import { VideoStudioScreen } from './screens/VideoStudioScreen';
import { VoiceStudioScreen } from './screens/VoiceStudioScreen';
import { ProjectArchitectScreen } from './screens/ProjectArchitectScreen';
import { TemplatesScreen } from './screens/TemplatesScreen';
import { HistoryScreen } from './screens/HistoryScreen';
import { WalletScreen } from './screens/WalletScreen';
import { ProfileScreen } from './screens/ProfileScreen';

import { 
  CoinTransactionEntity, 
  DailyCheckinDay, 
  GenerationEntity, 
  TemplateItem, 
  UserProfile 
} from './types';
import { 
  DEFAULT_PROFILE, 
  getCheckinDays, 
  getStoredGenerations, 
  getStoredProfile, 
  getStoredTransactions, 
  saveStoredGenerations, 
  saveStoredProfile, 
  saveStoredTransactions 
} from './services/storageService';
import { isGeminiKeyConfigured } from './services/geminiService';

export const App: React.FC = () => {
  const [currentTab, setCurrentTab] = useState<string>('home');
  const [prefillData, setPrefillData] = useState<any>(null);

  // Persistence State
  const [profile, setProfile] = useState<UserProfile>(getStoredProfile);
  const [generations, setGenerations] = useState<GenerationEntity[]>(getStoredGenerations);
  const [transactions, setTransactions] = useState<CoinTransactionEntity[]>(getStoredTransactions);
  const [checkinDays, setCheckinDays] = useState<DailyCheckinDay[]>(getCheckinDays);

  // Modals
  const [showWelcomeModal, setShowWelcomeModal] = useState<boolean>(() => {
    return !localStorage.getItem('future_ai_welcome_claimed_v1');
  });
  const [showCheckinModal, setShowCheckinModal] = useState<boolean>(false);
  const [showRewardedAdModal, setShowRewardedAdModal] = useState<boolean>(false);

  useEffect(() => {
    saveStoredProfile(profile);
  }, [profile]);

  useEffect(() => {
    saveStoredGenerations(generations);
  }, [generations]);

  useEffect(() => {
    saveStoredTransactions(transactions);
  }, [transactions]);

  // Coin Management Helpers
  const handleDeductCoins = (amount: number, title: string, reason: string): boolean => {
    if (profile.coinBalance < amount) {
      setShowRewardedAdModal(true);
      return false;
    }

    const newBalance = profile.coinBalance - amount;
    const newTx: CoinTransactionEntity = {
      id: 'tx_' + Date.now(),
      userId: 'user_default',
      amount: -amount,
      balanceAfter: newBalance,
      category: 'SPENT',
      title,
      reason,
      createdAt: Date.now()
    };

    setProfile(prev => ({
      ...prev,
      coinBalance: newBalance,
      totalCoinsSpent: prev.totalCoinsSpent + amount
    }));

    setTransactions(prev => [newTx, ...prev]);
    return true;
  };

  const handleAddCoins = (amount: number, category: any, title: string, reason: string) => {
    const newBalance = profile.coinBalance + amount;
    const newTx: CoinTransactionEntity = {
      id: 'tx_' + Date.now(),
      userId: 'user_default',
      amount,
      balanceAfter: newBalance,
      category,
      title,
      reason,
      createdAt: Date.now()
    };

    setProfile(prev => ({
      ...prev,
      coinBalance: newBalance,
      totalCoinsEarned: category === 'EARNED' ? prev.totalCoinsEarned + amount : prev.totalCoinsEarned,
      totalBonusCoins: category === 'BONUS' ? prev.totalBonusCoins + amount : prev.totalBonusCoins
    }));

    setTransactions(prev => [newTx, ...prev]);
  };

  const handleClaimWelcome = () => {
    handleAddCoins(1000, 'BONUS', 'Welcome Creator Grant 🎉', 'Starter package bonus for Future AI creator');
    localStorage.setItem('future_ai_welcome_claimed_v1', 'true');
    setShowWelcomeModal(false);
  };

  const handleDailyClaim = () => {
    const today = new Date().toDateString();
    localStorage.setItem('future_ai_last_checkin_v1', today);
    const currStreak = parseInt(localStorage.getItem('future_ai_checkin_streak_v1') || '0', 10);
    const newStreak = (currStreak % 7) + 1;
    localStorage.setItem('future_ai_checkin_streak_v1', newStreak.toString());

    const reward = [20, 30, 40, 50, 75, 100, 250][newStreak - 1] || 50;
    handleAddCoins(reward, 'BONUS', `Day ${newStreak} Streak Reward 🔥`, 'Daily streak check-in bonus');
    setCheckinDays(getCheckinDays());
    setShowCheckinModal(false);
  };

  const handleAdRewardClaim = (coins: number) => {
    handleAddCoins(coins, 'EARNED', 'Sponsor Video Reward 🎬', 'Rewarded video sponsor view');
  };

  const handleSaveGeneration = (newGen: GenerationEntity) => {
    setGenerations(prev => [newGen, ...prev]);
  };

  const handleToggleFavorite = (id: string) => {
    setGenerations(prev => prev.map(g => g.id === id ? { ...g, isFavorite: !g.isFavorite } : g));
  };

  const handleDeleteGeneration = (id: string) => {
    setGenerations(prev => prev.filter(g => g.id !== id));
  };

  const handleReusePrompt = (gen: GenerationEntity) => {
    setPrefillData({
      prompt: gen.prompt,
      style: gen.style,
      aspectRatio: gen.aspectRatio
    });
    if (gen.type === 'IMAGE' || gen.type === 'IMAGE_EDIT') setCurrentTab('image');
    else if (gen.type === 'VIDEO' || gen.type === 'IMAGE_TO_VIDEO') setCurrentTab('video');
    else if (gen.type === 'VOICE') setCurrentTab('voice');
    else if (gen.type === 'PROJECT') setCurrentTab('project');
  };

  const handleUseTemplate = (template: TemplateItem) => {
    setPrefillData({
      prompt: template.prompt,
      style: template.style,
      aspectRatio: template.aspectRatio
    });
    if (template.type === 'IMAGE') setCurrentTab('image');
    else if (template.type === 'VIDEO') setCurrentTab('video');
    else if (template.type === 'PROJECT') setCurrentTab('project');
  };

  const handleResetAllData = () => {
    localStorage.clear();
    setProfile(DEFAULT_PROFILE);
    setGenerations(getStoredGenerations());
    setTransactions(getStoredTransactions());
    setCheckinDays(getCheckinDays());
    setShowWelcomeModal(true);
  };

  return (
    <div className="min-h-screen bg-[#090c15] text-slate-100 flex flex-col selection:bg-indigo-500 selection:text-white">
      
      {/* Top Header */}
      <Navbar
        currentTab={currentTab}
        setCurrentTab={setCurrentTab}
        profile={profile}
        onOpenWallet={() => setCurrentTab('wallet')}
        onOpenCheckin={() => setShowCheckinModal(true)}
        onOpenBonus={() => setShowWelcomeModal(true)}
        isApiKeySet={isGeminiKeyConfigured()}
      />

      {/* Main Container */}
      <main className="flex-1 max-w-7xl mx-auto px-4 sm:px-6 pt-6 sm:pt-8 w-full">
        {currentTab === 'home' && (
          <HomeScreen
            onNavigate={(tab, prefill) => {
              if (prefill) setPrefillData(prefill);
              setCurrentTab(tab);
            }}
            profile={profile}
            recentGenerations={generations}
            onOpenCheckin={() => setShowCheckinModal(true)}
            onOpenRewardedAd={() => setShowRewardedAdModal(true)}
            onOpenBonus={() => setShowWelcomeModal(true)}
          />
        )}

        {currentTab === 'image' && (
          <ImageStudioScreen
            coinBalance={profile.coinBalance}
            onDeductCoins={handleDeductCoins}
            onSaveGeneration={handleSaveGeneration}
            prefillTemplate={prefillData}
          />
        )}

        {currentTab === 'video' && (
          <VideoStudioScreen
            coinBalance={profile.coinBalance}
            onDeductCoins={handleDeductCoins}
            onSaveGeneration={handleSaveGeneration}
            prefillTemplate={prefillData}
          />
        )}

        {currentTab === 'voice' && (
          <VoiceStudioScreen
            coinBalance={profile.coinBalance}
            onDeductCoins={handleDeductCoins}
            onSaveGeneration={handleSaveGeneration}
          />
        )}

        {currentTab === 'project' && (
          <ProjectArchitectScreen
            coinBalance={profile.coinBalance}
            onDeductCoins={handleDeductCoins}
            onSaveGeneration={handleSaveGeneration}
            prefillTemplate={prefillData}
          />
        )}

        {currentTab === 'templates' && (
          <TemplatesScreen
            onUseTemplate={handleUseTemplate}
          />
        )}

        {currentTab === 'history' && (
          <HistoryScreen
            generations={generations}
            onToggleFavorite={handleToggleFavorite}
            onDeleteGeneration={handleDeleteGeneration}
            onReusePrompt={handleReusePrompt}
          />
        )}

        {currentTab === 'wallet' && (
          <WalletScreen
            profile={profile}
            transactions={transactions}
            onOpenCheckin={() => setShowCheckinModal(true)}
            onOpenRewardedAd={() => setShowRewardedAdModal(true)}
            onAddCoins={handleAddCoins}
          />
        )}

        {currentTab === 'profile' && (
          <ProfileScreen
            profile={profile}
            onUpdateProfile={(updated) => setProfile(prev => ({ ...prev, ...updated }))}
            onAdminAddCoins={(amount) => handleAddCoins(amount, 'ADMIN', 'Admin Coin Grant', 'Granted from Profile Settings')}
            onResetAllData={handleResetAllData}
          />
        )}
      </main>

      {/* Mobile Bottom Navigation */}
      <BottomNav
        currentTab={currentTab}
        setCurrentTab={setCurrentTab}
      />

      {/* Modals */}
      <WelcomeModal
        isOpen={showWelcomeModal}
        onClose={() => setShowWelcomeModal(false)}
        onClaim={handleClaimWelcome}
        coinsAmount={1000}
      />

      <DailyCheckinModal
        isOpen={showCheckinModal}
        onClose={() => setShowCheckinModal(false)}
        days={checkinDays}
        onClaimToday={handleDailyClaim}
        canClaim={!checkinDays.find(d => d.isToday)?.isClaimed}
      />

      <RewardedAdModal
        isOpen={showRewardedAdModal}
        onClose={() => setShowRewardedAdModal(false)}
        onRewardClaimed={handleAdRewardClaim}
      />

    </div>
  );
};
