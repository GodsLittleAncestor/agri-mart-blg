import datetime
import warnings

import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestRegressor

from src.component.encoder import dict_to_str
from src.utils.data_utils import load_data_sql
from src.utils.date_utils import get_date_range

warnings.filterwarnings('ignore')


class Rfr:
    def __init__(self, crop, params, conf):
        self.crop = crop
        self.params = params
        self.conf = conf
        self.window_size = 10

    def start(self):
        """ begin """
        self.load_data()
        self.sliding_window()
        self.fit()
        self.predict()

    def load_data(self):
        """加载数据集"""
        self.data_series = load_data_sql(self.crop, self.params['freq'])

    def sliding_window(self):
        """ 滑动窗口构建数据集 """
        self.windows, self.labels = list(), list()
        self.data_values = self.data_series.values
        for i in range(len(self.data_values) - self.window_size):
            self.windows.append(self.data_values[i:i + self.window_size])
            self.labels.append(self.data_values[i + self.window_size])
        self.windows = np.array(self.windows).squeeze()
        self.labels = np.array(self.labels).squeeze()

    def fit(self):
        """训练"""
        self.model = RandomForestRegressor(max_features=self.conf['max_features'],
                                           min_samples_leaf=self.conf['min_samples_leaf'],
                                           n_estimators=self.conf['n_estimators'],
                                           random_state=self.conf['random_state'],
                                           oob_score=True)
        self.model.fit(self.windows, self.labels)
        # 拟合
        self.fittedvalue = self.model.predict(self.windows)
        self.fittedvalue = pd.Series(self.fittedvalue, index=self.data_series.index[self.window_size:])

    def predict(self):
        """预测训练集和测试集"""
        predict_list = list()
        next_window = self.data_values[-self.window_size:]
        next_window = np.array(next_window).reshape(1, -1)
        for i in range(self.params['limit']):
            out = self.model.predict(next_window)
            predict_list.append(out.item())
            next_window = np.append(next_window[:, 1:], out)
            next_window = np.array(next_window).reshape(1, -1)
        # 日期索引
        date_str = datetime.datetime.strftime(self.data_series.index[-1] + datetime.timedelta(1), '%Y-%m-%d')
        new_index = get_date_range(date_str, self.params['limit'])
        self.predict_series = pd.Series(predict_list, index=new_index)


def Rfr_main(crop, params, conf):
    rfr = Rfr(crop, params, conf)
    rfr.start()

    return {
        'original': dict_to_str(rfr.data_series.to_dict()),
        'fitted': dict_to_str(rfr.fittedvalue.to_dict()),
        'future': dict_to_str(rfr.predict_series.to_dict())
    }


if __name__ == '__main__':
    from src.config.default_params import *

    model = 'RFR'
    crop = '油菜'
    res = Rfr_main(crop, DEFAULT_PARAMS, DEFAULT_CONF[model])
    print(res)
