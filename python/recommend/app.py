import os

from flask import Flask
from flask_cors import CORS

os.chdir(os.path.dirname(os.path.abspath(__file__)))

app = Flask(__name__)


@app.route('/')
def hello_world():
    return 'Hello, World!'


if __name__ == '__main__':
    CORS(app)
    app.run(debug=False, port=5000)
