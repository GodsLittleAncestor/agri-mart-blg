import datetime
import os
import warnings

import numpy as np
import pandas as pd
from sklearn.preprocessing import MinMaxScaler
from tensorflow.python.keras.layers import Dense, LSTM
from tensorflow.python.keras.models import Sequential

from src.component.encoder import dict_to_str
from src.utils.data_utils import load_data_sql
from src.utils.date_utils import get_date_range

warnings.filterwarnings('ignore')
os.environ['CUDA_VISIBLE_DEVICES'] = '2'  # 防止显存不够(exit code -1073740791...)


class Lstm:
    def __init__(self, crop, params, conf):
        self.crop = crop
        self.params = params
        self.conf = conf
        self.look_back = 1
        self.scaler = MinMaxScaler(feature_range=(0, 1))

    def start(self):
        """ begin """
        self.load_data()
        self.normalize()
        self.create_dataset()
        self.reshape()
        self.fit()
        self.predict()

    def load_data(self):
        """加载数据集"""
        self.data_series = load_data_sql(self.crop, self.params['freq'])

    def normalize(self):
        """Min-Max归一化"""
        data_series = np.array(self.data_series).reshape(-1, 1)
        self.data_series_norm = self.scaler.fit_transform(data_series)


    def create_dataset(self):
        """将数组转化为矩阵"""
        # X: t时刻的值, Y: t+1时刻的值
        dataX, dataY = list(), list()
        for i in range(len(self.data_series_norm) - self.look_back - 1):
            dataX.append(self.data_series_norm[i:(i + self.look_back), 0])
            dataY.append(self.data_series_norm[i + self.look_back, 0])
        self.X, self.y = np.array(dataX), np.array(dataY)

    def reshape(self):
        """reshape input to be [samples, time steps, features]"""
        self.X = np.reshape(self.X, (self.X.shape[0], 1, self.X.shape[1]))

    def fit(self):
        '''训练模型'''
        # 创建 LSTM 网络
        self.model = Sequential()
        self.model.add(LSTM(self.conf['LSTM units'], input_shape=(1, self.look_back)))
        self.model.add(Dense(self.conf['Dense units']))
        self.model.compile(loss='mean_squared_error', optimizer='adam')
        self.model.fit(self.X, self.y, epochs=self.conf['epochs'], batch_size=self.conf['batch_size'],
                       verbose=self.conf['verbose'])
        # 拟合
        fittedvalue = self.model.predict(self.X)
        # 反归一化
        fittedvalue = self.scaler.inverse_transform(fittedvalue).flatten()
        self.fittedvalue = pd.Series(fittedvalue, index=self.data_series.index[:-(self.look_back+1)])

    def once_forecast(self, history, n_input):
        # flatten data
        data = np.array(history)
        data = data.reshape((data.shape[0] * data.shape[1], data.shape[2]))
        # retrieve last observations for input data
        input_x = data[-n_input:, 0]
        # reshape into [1, n_input, 1]
        input_x = input_x.reshape((1, len(input_x), 1))
        # forecast the next week
        yhat = self.model.predict(input_x, verbose=0)
        # we only want the vector forecast
        yhat = yhat[0]
        return yhat

    def predict(self):
        """预测未来"""
        history = list(self.X)
        future = []
        for i in range(self.params['limit']):
            yhat_sequence = self.once_forecast(history, 1)
            future.append(yhat_sequence)
            yhat_sequence = yhat_sequence.reshape(len(yhat_sequence), 1)
            history.append(yhat_sequence)
        start_date_str = datetime.datetime.strftime(self.data_series.index[-1], '%Y-%m-%d')
        future_index = get_date_range(start_date_str, self.params['limit'])
        # 反归一化
        future = self.scaler.inverse_transform(future).flatten()
        self.predict_series = pd.Series(future, index=future_index)



def LSTM_main(crop, params, conf):
    lstm = Lstm(crop, params, conf)
    lstm.start()
    return {
        'original': dict_to_str(lstm.data_series.to_dict()),
        'fitted': dict_to_str(lstm.fittedvalue.to_dict()),
        'future': dict_to_str(lstm.predict_series.to_dict())
    }


if __name__ == '__main__':
    from src.config.default_params import *

    model = 'LSTM'
    crop = '油菜'
    res = LSTM_main(crop, DEFAULT_PARAMS, DEFAULT_CONF[model])
    print(res)
