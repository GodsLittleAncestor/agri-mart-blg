import datetime
import warnings

import pandas as pd
from scipy.stats import linregress

from src.component.encoder import dict_to_str
from src.utils.data_utils import load_data_sql
from src.utils.date_utils import get_date_range

warnings.filterwarnings('ignore')


class Lr:
    def __init__(self, crop, params, conf):
        self.crop = crop
        self.params = params
        self.conf = conf

    def start(self):
        """ begin """
        self.load_data()
        self.fit()
        self.predict()

    def load_data(self):
        """加载数据集,返回DataFrame格式"""
        self.data_series = load_data_sql(self.crop, self.params['freq'])

    def fit(self):
        """ 训练 """
        self.slope, self.intercept, r, p, std_err = linregress(range(len(self.data_series)), self.data_series.values)
        # 拟合
        exp = range(len(self.data_series)) * self.slope + self.intercept
        self.fittedvalue = pd.Series(exp, self.data_series.index)

    def predict(self):
        """ 预测未来 """
        start = str(self.data_series.index[-1].date() + datetime.timedelta(days=1))
        levels = {'1D': 'day', '7D': 'week', '1M': 'month', '1Y': 'year'}
        future_index = list(get_date_range(start, self.params['limit'], levels[self.params['freq']]))
        future_value = self.slope * range(len(self.data_series),
                                          len(self.data_series) + len(future_index)) + self.intercept
        self.predict_series = pd.Series(future_value, index=future_index)


def LR_main(crop, params, conf):
    """原数据"""
    lr = Lr(crop, params, conf)
    lr.start()
    return {
        'original': dict_to_str(lr.data_series.to_dict()),
        'fitted': dict_to_str(lr.fittedvalue.to_dict()),
        'future': dict_to_str(lr.predict_series.to_dict())
    }


if __name__ == '__main__':
    from src.config.default_params import *

    model = 'LR'
    crop = '油菜'
    res = LR_main(crop, DEFAULT_PARAMS, DEFAULT_CONF[model])
    print(res)
