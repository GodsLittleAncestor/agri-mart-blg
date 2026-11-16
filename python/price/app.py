import os

# 修改工作路径,覆盖pycharm默认的
os.chdir(os.path.dirname(os.path.abspath(__file__)))

from flask import jsonify
from flask_cors import CORS

from src.component.encoder import JSONEncoder
from src.domain.db_model import app

from blueprint.price import bp_data

# json序列化model
app.json_encoder = JSONEncoder

# 注册蓝图
app.register_blueprint(bp_data)


@app.route('/')
def hello_world():
    return jsonify(status=1, message='Hello World!', data=None)


if __name__ == '__main__':
    CORS(app)
    app.run(debug=False, port=5000)
