# -*-coding:utf-8-*-
import time
import pandas as pd
import pymysql


def get_usersDF():
    """
    用户刻画，获取用户最感兴趣的topK个类别及其兴趣强度
    up —— user profile
    :param in_file: user ratings file
    :return: a dict, key userid, value [(category1,ratio1),(category2,ratio2)...]
    """
    mydb = pymysql.connect(
        host="localhost",  # 数据库主机地址
        user="root",  # 数据库用户名
        passwd="123456",  # 数据库密码
        database="rongxiaotong",
    )
    mycursor = mydb.cursor()
    sql = """
        SELECT user_name, address, amount, item, repayment_period, finance.success
        FROM tb_financing_intention
        left join (select own_name, count(status) success
            from tb_finance
            where status=2
            group by own_name) finance
        on tb_financing_intention.user_name=finance.own_name;
        """
    mycursor.execute(sql)
    result = mycursor.fetchall()
    df = pd.DataFrame(list(result))
    df.columns = ['userName', 'address', 'amount', 'item', 'repayment_period', 'success']
    return df


class ContentBased:
    """
    基于内容推荐
    """

    def __init__(self):
        # 获取用户数据, DataFrame形式
        self.userDF = get_usersDF()

    def get_cate_item(self, userName, userAmount, userRepaymentPeriod):
        """
        获取类型-物品对应的dict
        :param userName: 用户名称
        :param userAmount: 用户的金额
        :param userRepaymentPeriod: 用户贷款的期限
        :return: cate_item
        """

        # 从DataFrame中提取项目信息
        items = self.userDF['userName'].values

        # 获取用户的地址、金额、作物类型、还款期限和成功次数情况
        addresses = self.userDF['address'].values
        amounts = self.userDF['amount'].values
        crops = self.userDF['item'].values
        repayment_periods = self.userDF['repayment_period'].values
        successes = self.userDF['success'].values

        # 得到item的评分
        item_score = {}
        for item, success in zip(items, successes):
            # 如果成功次数为NaN，则设置默认分数为1；否则，根据条件计算分数
            if pd.isna(success):
                score = 1
            else:
                # 次数小于5次，每次得分+0.2分
                if success <= 5:
                    score = 1 + success * 0.2
                # 大于5次，每次+0.1分
                else:
                    score = 2 + (success - 5) * 0.1
            item_score[item] = score

        # 根据用户的金额和还款期限计算得分
        amount_scores = self.get_number_score(amounts, target=userAmount)
        repayment_periods_scores = self.get_number_score(repayment_periods, target=userRepaymentPeriod)

        self.userDF['amount_scores'] = amount_scores
        self.userDF['repayment_periods_scores'] = repayment_periods_scores

        # 得到item中不同种类的权重
        item_weight = {}
        for item, address, crop in zip(items, addresses, crops):
            # 分配权重给不同的属性（地址占比0.7和作物类型占比0.3）
            item_weight[item] = {}
            # 对于每个item，都需要乘上该用户的评分
            item_weight[item][address] = 0.7 * item_score[item]
            item_weight[item][crop] = 0.3 * item_score[item]

        # 得到item中不同种类的得分
        item_cate = {}
        for itemid, amount_score, repayment_periods_score in zip(items, amount_scores, repayment_periods_scores):
            if userName == itemid:
                continue
            if itemid not in item_cate:
                item_cate[itemid] = {}

            for cate in item_weight[itemid]:
                if cate not in item_cate[itemid]:
                    item_cate[itemid][cate] = 0
                # 计算最终的得分
                # 贷款金额分数 * 还款期限分数 * 该item的权重
                item_cate[itemid][cate] += amount_score * repayment_periods_score * item_weight[itemid][cate]

        # 初始化一个空的字典，用于存储按照种类重新组织的推荐数据
        recode = {}
        # 遍历item_cate字典的每个项目（item）
        for item in item_cate:
            # 遍历每个项目对应的种类（genre）及其得分
            for genre in item_cate[item]:
                # 如果该种类不在recode字典中，就在recode中创建一个新的字典用于存储该种类的项目
                if genre not in recode:
                    recode[genre] = {}
                # 将当前项目的得分存储到recode字典中对应种类的项目列表中
                recode[genre][item] = item_cate[item][genre]

        return recode

    def get_number_score(self, arr, target=10000, t_min=0, t_max=1):
        """
        计算数字得分，将数组中每个元素与目标值的绝对差异转换为指定范围内的分数
        :param arr: 输入的数组
        :param target: 目标值
        :param t_min: 结果范围的最小值
        :param t_max: 结果范围的最大值
        :return: 转换后的分数数组
        """
        # 计算每个元素与目标值的绝对差异
        arr = [abs(i - target) for i in arr]
        # 初始化一个空数组，用于存储归一化后的得分
        norm_arr = []
        # 计算范围的差异
        diff = t_max - t_min
        # 计算输入数组的最大值和最小值
        max_arr = max(arr)
        min_arr = min(arr)
        # 计算输入数组的差异
        diff_arr = max_arr - min_arr
        # 遍历数组，将每个元素的得分归一化到指定范围内
        for i in arr:
            temp = t_max - (((i - min_arr) * diff) / diff_arr) + t_min
            norm_arr.append(temp)
        # 返回归一化后的得分数组
        return norm_arr

    def recommend(self, userName, topK=4):
        """
        生成推荐结果
        :param userName: 用户名称
        :param topK: 返回的推荐结果数量，默认为4
        :return: 推荐结果字典，包含物品及其推荐得分
        """

        # 从用户数据中获取特定用户的信息
        userDF = self.userDF.query(f"userName=='{userName}'")

        # 如果用户数据为空，返回空结果
        if userDF.empty:
            return

        # 获取用户信息
        userAddress = userDF['address'].values[0]
        userAmount = userDF['amount'].values[0]
        userCrop = userDF['item'].values[0]
        userRepaymentPeriod = userDF['repayment_period'].values[0]

        # 获取类型-物品对应的字典
        cate_item = self.get_cate_item(userName, userAmount, userRepaymentPeriod)

        # 根据用户地址和贷款种类获取推荐数据
        recommend_address = cate_item.get(userAddress, {})
        recommend_crop = cate_item.get(userCrop, {})

        # 合并地址和贷款种类的推荐数据
        recommend_res = recommend_address
        for k in recommend_crop.keys():
            recommend_res[k] = recommend_res.get(k, 0) + recommend_crop.get(k, 0)

        # 对推荐结果进行排序，取前topK个
        recommend_res = sorted(recommend_res.items(), key=lambda kv: (kv[1], kv[0]), reverse=True)
        recommend_res = dict(recommend_res[:topK])

        # 如果推荐结果数量不足topK，通过用户的平均得分进行补充推荐
        if len(recommend_res) < topK:
            # 计算用户数据中的平均得分
            self.userDF['mean'] = self.userDF[['amount_scores', 'repayment_periods_scores']].mean(axis=1)

            # 对用户数据按照平均得分进行降序排序
            userDF = self.userDF.sort_values('mean', ascending=False)
            items = userDF['id'].values
            scores = userDF['mean'].values
            k = len(recommend_res)

            # 遍历排序后的用户数据，补充推荐结果
            for item, scores in zip(items, scores):
                if item == userName or item in recommend_res:
                    continue
                recommend_res[item] = scores
                k += 1
                if k == topK:
                    break

        return recommend_res


if __name__ == '__main__':
    recom_res = ContentBased()
    print('content based result', recom_res.recommend(userName='bgc', topK=4))
