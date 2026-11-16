import pandas as pd
import pymysql

from src.config.db import *
from src.domain.db_model import Price


def process_missing(data, type):
    """处理缺失值"""
    if type == 'drop':
        data.dropna(inplace=True)
    elif type == 'none':
        pass
    elif type == 'fill':
        data.fillna(axis=0, method='ffill', inplace=True)


def load_data_sql(crop, freq='1D', miss_type='drop'):
    """从mysql加载数据"""
    conn = pymysql.connect(host=IP, port=int(PORT), user=USERNAME, password=PASSWORD, database=DATABASE)

    sql = "select * from {} where prodName=%(crop)s".format(Price.__tablename__)
    params = {'crop': crop}
    data = pd.read_sql(sql, con=conn, params=params)
    # 取date和price两列,同时设置date为索引
    data.set_index('pubDate', inplace=True)
    data = data[['avgPrice']]
    # 处理缺失数据
    try:
        data = data.resample(freq).mean()  # 重采样
    except Exception:
        pass
    process_missing(data, miss_type)
    return pd.Series(data.values.squeeze(), index=data.index)