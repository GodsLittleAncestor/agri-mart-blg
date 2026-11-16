from flask import Blueprint, request, jsonify

from src.domain.db_model import Price

bp_data = Blueprint('price', __name__, url_prefix='/price')

@bp_data.route('/crops', methods=['POST'])
def crops_by_city():
    """获取所有crop列表"""
    crop_list = Price.query.with_entities(Price.prodName.distinct()).all()
    distinct_crops = [row[0] for row in crop_list]
    data = {'crop_list': distinct_crops}
    return jsonify(status=1, message='获取成功', data=data)