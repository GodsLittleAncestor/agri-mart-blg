""" 请求的默认参数,如果不传,使用这些参数 """
DEFAULT_MODEL = 'ARIMA'
DEFAULT_PARAMS = {
    'freq': '1D', 'limit': 7
}
DEFAULT_CONF = {
    'ARIMA': {
        'p': 1,
        'd': 0,
        'q': 1
    },
    'LR': {},
    'LSTM': {
        'LSTM units': 4,
        'Dense units': 1,
        'epochs': 10,
        'batch_size': 1,
        'verbose': 2
    },
    'RFR': {
        'max_features': 'log2',
        'min_samples_leaf': 1,
        'n_estimators': 1,
        'random_state': 60
    }
}
