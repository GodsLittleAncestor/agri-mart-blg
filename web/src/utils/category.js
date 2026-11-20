/* 全站商品分类定义（首页左栏 + 商城筛选共用）
   keys 用于按商品标题做关键词归类，命中顺序即优先级 */
import { Apple, Carrot, Sprout, Wheat, Coffee, Egg, Fish } from 'lucide-vue-next'

export const CATEGORIES = [
  { name: '时令水果', icon: Apple, keys: ['桃', '杏', '葡萄', '石榴', '樱桃', '苹果', '梨', '橙', '柑', '橘', '柚', '枣', '梅', '莓', '果'] },
  { name: '新鲜蔬菜', icon: Carrot, keys: ['洋葱', '佛手瓜', '山药', '蒜', '葱', '辣椒', '番茄', '土豆', '白菜', '萝卜', '笋', '菜', '茄子', '豆角', '莲藕', '姜'] },
  { name: '菌菇干货', icon: Sprout, keys: ['菌', '菇', '木耳', '干货', '笋干', '黄花'] },
  { name: '米面粮油', icon: Wheat, keys: ['大米', '米', '面', '粉条', '油', '小米', '玉米', '杂粮', '粉'] },
  { name: '名茶饮品', icon: Coffee, keys: ['茶', '龙井', '毛尖'] },
  { name: '肉禽蛋品', icon: Egg, keys: ['鸡', '鸭', '牛', '猪', '蛋', '奶', '腊肉', '火腿'] },
  { name: '水产海鲜', icon: Fish, keys: ['鱼', '虾', '蟹', '贝', '海带', '紫菜', '海参'] },
]

/* 按标题匹配分类，未命中返回「其他」 */
export function matchCategory(title, fallback = '其他') {
  const t = String(title || '')
  for (const c of CATEGORIES) {
    if (c.keys.some((k) => t.includes(k))) return c.name
  }
  return fallback
}
