import { 
  CoinEconomyConfig, 
  CoinTransactionEntity, 
  DailyCheckinDay, 
  GenerationEntity, 
  TemplateItem, 
  UserProfile 
} from '../types';

const STORAGE_KEYS = {
  PROFILE: 'future_ai_profile_v1',
  GENERATIONS: 'future_ai_generations_v1',
  TRANSACTIONS: 'future_ai_transactions_v1',
  ECONOMY: 'future_ai_economy_v1',
  LAST_CHECKIN: 'future_ai_last_checkin_v1',
  CHECKIN_STREAK: 'future_ai_checkin_streak_v1',
  AD_WATCHES_TODAY: 'future_ai_ad_watches_v1',
  AD_LAST_DATE: 'future_ai_ad_last_date_v1',
  WELCOME_CLAIMED: 'future_ai_welcome_claimed_v1'
};

export const DEFAULT_ECONOMY: CoinEconomyConfig = {
  costImage: 30,
  costImageEdit: 30,
  costVideo: 100,
  costImageToVideo: 100,
  costVoice: 20,
  costProject: 50,
  costPromptEnhance: 5,
  adRewardCoins: 10,
  dailyAdLimit: 5,
  welcomeBonusCoins: 1000
};

export const DEFAULT_PROFILE: UserProfile = {
  name: 'Alex Rivera',
  email: 'alex.rivera@futureai.io',
  phone: '+1 (555) 382-9104',
  plan: 'Pro Creator',
  avatarUrl: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop&q=80',
  coinBalance: 1000,
  totalCoinsSpent: 0,
  totalCoinsEarned: 0,
  totalBonusCoins: 1000,
  isVerified: true
};

export const TEMPLATES_DATA: TemplateItem[] = [
  {
    id: 't1',
    title: 'YouTube High-CTR Tech Thumbnail',
    category: 'YouTube Thumbnail',
    description: 'Bold, neon-accented futuristic creator aesthetic with glowing gradients.',
    prompt: 'A high-impact YouTube video thumbnail featuring a sleek futuristic AI holographic sphere glowing with neon blue and magenta lighting, expressive tech reviewer silhouette in background, dramatic volumetric rim light, 8k crisp details',
    type: 'IMAGE',
    style: 'Cinematic',
    aspectRatio: '16:9',
    previewUrl: 'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600&auto=format&fit=crop&q=80',
    tags: ['YouTube', 'Thumbnail', 'Tech', 'Neon']
  },
  {
    id: 't2',
    title: 'Luxury Watch Commercial Product Ad',
    category: 'Product Photography',
    description: 'Clean studio lighting, dark graphite water reflections, premium luxury.',
    prompt: 'Commercial product photography of a luxury minimalist titanium chronograph watch placed on a dark wet obsidian stone with subtle water ripples, sharp reflections, soft studio spotlight, macro 8k photorealistic',
    type: 'IMAGE',
    style: 'Product Photography',
    aspectRatio: '1:1',
    previewUrl: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600&auto=format&fit=crop&q=80',
    tags: ['Product', 'Luxury', 'Commercial', 'Studio']
  },
  {
    id: 't3',
    title: 'Cinematic Drone Sunrise Valley',
    category: 'Cinematic Video',
    description: 'Breathtaking aerial pan over misty valleys and morning sunlight.',
    prompt: 'A cinematic aerial shot of a beautiful hillside village during sunrise, golden light breaking through morning fog, villagers walking on cobblestone path, realistic motion, 4k 60fps drone shot',
    type: 'VIDEO',
    style: 'Drone Shot',
    aspectRatio: '16:9',
    previewUrl: 'https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=600&auto=format&fit=crop&q=80',
    tags: ['Video', 'Drone', 'Landscape', 'Sunrise']
  },
  {
    id: 't4',
    title: 'Cyberpunk Neo-Tokyo Movie Poster',
    category: 'Movie Poster',
    description: 'Atmospheric rain-slicked city streets with neon Kanji and towering skyscrapers.',
    prompt: 'An epic cinematic movie poster of a solitary figure wearing a tech trench coat overlooking a sprawling rain-slicked neo-Tokyo cyberpunk metropolis, holographic neon advertisements, deep moody contrast, masterpiece',
    type: 'IMAGE',
    style: 'Movie Poster',
    aspectRatio: '9:16',
    previewUrl: 'https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600&auto=format&fit=crop&q=80',
    tags: ['Poster', 'Cyberpunk', 'Movie', 'Sci-Fi']
  },
  {
    id: 't5',
    title: 'Gourmet Artisan Wagyu Burger Ad',
    category: 'Food Advertisement',
    description: 'Mouth-watering close-up with melting cheese, sesame brioche, and crispy texture.',
    prompt: 'Close-up gourmet photography of a double smoked wagyu burger with melted aged cheddar cheese dripping down, fresh crispy lettuce and tomatoes on a toasted brioche bun, studio commercial food lighting',
    type: 'IMAGE',
    style: 'Food Photography',
    aspectRatio: '4:3',
    previewUrl: 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80',
    tags: ['Food', 'Commercial', 'Burger', 'Restaurant']
  },
  {
    id: 't6',
    title: 'E-Commerce Food Ordering Platform',
    category: 'Full Stack Website',
    description: 'Modern dark-themed food delivery SaaS with cart, menu, and admin order tracker.',
    prompt: 'Create a modern online food ordering website with home hero section, live restaurant menu cards, interactive cart drawer, checkout modal, and admin order tracker dashboard.',
    type: 'PROJECT',
    style: 'Full Stack Website',
    aspectRatio: '16:9',
    previewUrl: 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=600&auto=format&fit=crop&q=80',
    tags: ['Project', 'E-commerce', 'Food', 'SaaS']
  },
  {
    id: 't7',
    title: 'High Fashion Metallic Silk Portrait',
    category: 'Fashion',
    description: 'Editorial magazine photography with natural lighting and elegant drapery.',
    prompt: 'Editorial high fashion portrait of a model in haute couture metallic silk apparel, soft natural diffused studio light, high-fashion magazine aesthetic, sharp eyes, photorealistic skin texture, 8k',
    type: 'IMAGE',
    style: 'Portrait',
    aspectRatio: '3:4',
    previewUrl: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=600&auto=format&fit=crop&q=80',
    tags: ['Fashion', 'Vogue', 'Portrait', 'Editorial']
  },
  {
    id: 't8',
    title: 'Viral Neon Sneaker Hover Loop',
    category: 'Short/Reel',
    description: 'Dynamic vertical video with electric spark particles and smooth lighting.',
    prompt: 'Dynamic vertical 9:16 short reel of neon sneakers transforming and hovering with electric spark particles, fast energetic movement, clean studio background, viral social media video',
    type: 'VIDEO',
    style: 'Social Reel',
    aspectRatio: '9:16',
    previewUrl: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&auto=format&fit=crop&q=80',
    tags: ['Reel', 'Shorts', 'TikTok', 'Vertical']
  }
];

export const getStoredProfile = (): UserProfile => {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.PROFILE);
    if (raw) return JSON.parse(raw);
  } catch (e) {
    console.error('Failed to load profile', e);
  }
  return DEFAULT_PROFILE;
};

export const saveStoredProfile = (profile: UserProfile) => {
  try {
    localStorage.setItem(STORAGE_KEYS.PROFILE, JSON.stringify(profile));
  } catch (e) {
    console.error('Failed to save profile', e);
  }
};

export const getStoredGenerations = (): GenerationEntity[] => {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.GENERATIONS);
    if (raw) return JSON.parse(raw);
  } catch (e) {
    console.error('Failed to load generations', e);
  }
  return [
    {
      id: 'gen_init_1',
      userId: 'user_default',
      type: 'IMAGE',
      prompt: 'Cyberpunk futuristic neon city with flying cars in rainy dusk, 8k resolution',
      model: 'imagen-3.0-generate-002',
      status: 'COMPLETED',
      outputUrl: 'https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800&auto=format&fit=crop&q=80',
      aspectRatio: '16:9',
      style: 'Cinematic',
      isFavorite: true,
      createdAt: Date.now() - 3600000 * 2
    },
    {
      id: 'gen_init_2',
      userId: 'user_default',
      type: 'PROJECT',
      prompt: 'Real-time Crypto Portfolio Tracker with Live Sparklines',
      model: 'gemini-2.5-flash',
      status: 'COMPLETED',
      style: 'Web SaaS',
      isFavorite: false,
      createdAt: Date.now() - 3600000 * 5
    }
  ];
};

export const saveStoredGenerations = (items: GenerationEntity[]) => {
  try {
    localStorage.setItem(STORAGE_KEYS.GENERATIONS, JSON.stringify(items));
  } catch (e) {
    console.error('Failed to save generations', e);
  }
};

export const getStoredTransactions = (): CoinTransactionEntity[] => {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.TRANSACTIONS);
    if (raw) return JSON.parse(raw);
  } catch (e) {
    console.error('Failed to load transactions', e);
  }
  return [
    {
      id: 'tx_welcome',
      userId: 'user_verified_account',
      amount: 1000,
      balanceAfter: 1000,
      category: 'BONUS',
      title: 'Welcome Bonus 🎉',
      reason: 'New Account Verification Bonus (1,000 Free Coins)',
      createdAt: Date.now() - 86400000
    }
  ];
};

export const saveStoredTransactions = (items: CoinTransactionEntity[]) => {
  try {
    localStorage.setItem(STORAGE_KEYS.TRANSACTIONS, JSON.stringify(items));
  } catch (e) {
    console.error('Failed to save transactions', e);
  }
};

export const getCheckinDays = (): DailyCheckinDay[] => {
  const lastCheckinStr = localStorage.getItem(STORAGE_KEYS.LAST_CHECKIN);
  const streak = parseInt(localStorage.getItem(STORAGE_KEYS.CHECKIN_STREAK) || '1', 10);
  const today = new Date().toDateString();
  const isClaimedToday = lastCheckinStr === today;

  const rewards = [20, 30, 40, 50, 75, 100, 250];

  return rewards.map((reward, idx) => {
    const dayNum = idx + 1;
    const isToday = isClaimedToday ? dayNum === streak : dayNum === ((streak % 7) + 1);
    const isClaimed = dayNum < (isClaimedToday ? streak + 1 : ((streak % 7) + 1));
    const isLocked = dayNum > (isClaimedToday ? streak : ((streak % 7) + 1));

    return {
      dayNumber: dayNum,
      rewardCoins: reward,
      isClaimed,
      isToday,
      isLocked
    };
  });
};
