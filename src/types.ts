export type GenerationType = 
  | 'IMAGE'
  | 'IMAGE_EDIT'
  | 'VIDEO'
  | 'IMAGE_TO_VIDEO'
  | 'VOICE'
  | 'PROJECT'
  | 'PROMPT_ENHANCE';

export type GenerationStatus = 
  | 'QUEUED'
  | 'GENERATING'
  | 'PROCESSING'
  | 'COMPLETED'
  | 'FAILED';

export type CoinCategory = 
  | 'BONUS'
  | 'EARNED'
  | 'SPENT'
  | 'PURCHASE'
  | 'ADMIN'
  | 'REFUND';

export interface GenerationEntity {
  id: string;
  userId: string;
  type: GenerationType;
  prompt: string;
  enhancedPrompt?: string;
  model: string;
  status: GenerationStatus;
  outputUrl?: string;
  base64Data?: string;
  aspectRatio?: string;
  style?: string;
  metadataJson?: string;
  projectJson?: string;
  audioDurationSeconds?: number;
  isFavorite: boolean;
  createdAt: number;
}

export interface CoinTransactionEntity {
  id: string;
  userId: string;
  amount: number;
  balanceAfter: number;
  category: CoinCategory;
  type?: GenerationType;
  title: string;
  reason: string;
  generationId?: string;
  createdAt: number;
}

export interface ProjectFile {
  name: string;
  path: string;
  content: string;
  language: string;
}

export interface GeneratedProject {
  id: string;
  name: string;
  description: string;
  projectType: string;
  folderStructure: string;
  files: ProjectFile[];
  readme: string;
  installInstructions: string;
  previewHtml?: string;
}

export interface TemplateItem {
  id: string;
  title: string;
  category: string;
  description: string;
  prompt: string;
  type: GenerationType;
  style: string;
  aspectRatio: string;
  previewUrl: string;
  tags: string[];
}

export interface UserProfile {
  name: string;
  email: string;
  phone: string;
  plan: string;
  avatarUrl: string;
  coinBalance: number;
  totalCoinsSpent: number;
  totalCoinsEarned: number;
  totalBonusCoins: number;
  isVerified: boolean;
}

export interface CoinEconomyConfig {
  costImage: number;
  costImageEdit: number;
  costVideo: number;
  costImageToVideo: number;
  costVoice: number;
  costProject: number;
  costPromptEnhance: number;
  adRewardCoins: number;
  dailyAdLimit: number;
  welcomeBonusCoins: number;
}

export interface DailyCheckinDay {
  dayNumber: number;
  rewardCoins: number;
  isClaimed: boolean;
  isToday: boolean;
  isLocked: boolean;
}

export interface CoinPackage {
  id: string;
  coins: number;
  bonusCoins: number;
  priceUsd: string;
  badge?: string;
  isPopular?: boolean;
}

export interface RewardedAdCreative {
  id: string;
  brandName: string;
  title: string;
  description: string;
  ctaText: string;
  logoUrl: string;
  bannerUrl: string;
  durationSeconds: number;
}
