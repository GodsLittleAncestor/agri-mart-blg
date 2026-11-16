from flask import Flask
from flask_sqlalchemy import SQLAlchemy

from src.config.db import *

app = Flask(__name__)
ctx = app.app_context()
ctx.push()

app.config['SQLALCHEMY_DATABASE_URI'] = 'mysql+pymysql://{}:{}@{}:{}/{}'.format(USERNAME, PASSWORD, IP, PORT, DATABASE)
app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False
app.config['SQLALCHEMY_MAX_OVERFLOW'] = 5
app.config['SQLALCHEMY_POOL_SIZE'] = 20
app.config['SQLALCHEMY_POOL_TIMEOUT'] = 5
app.secret_key = 'QingRuan'

db = SQLAlchemy(app)


class Price(db.Model):
    """融销通"""
    __tablename__ = 'tb_price'

    id = db.Column(db.BigInteger, primary_key=True, autoincrement=True)
    prodName = db.Column(db.String(64))
    prodCat = db.Column(db.String(64))
    prodPcat = db.Column(db.String(64))
    lowPrice = db.Column(db.Float)
    highPrice = db.Column(db.Float)
    avgPrice = db.Column(db.Float)
    unitInfo = db.Column(db.String(32))
    pubDate = db.Column(db.DateTime)
    specInfo = db.Column(db.String(64))
    place = db.Column(db.String(64))

    def __repr__(self):
        desc = self.__class__.__name__ + '{'
        for field in self.keys():
            desc += '{}={},'.format(field, getattr(self, field))
        desc += '}'
        return desc

    @staticmethod
    def keys():
        return [
            'id', 'prodName', 'prodCat', 'prodPcat', 'lowPrice',
            'highPrice', 'avgPrice', 'unitInfo', 'pubDate',
            'specInfo', 'place'
        ]

    def __getitem__(self, item):
        return getattr(self, item)
