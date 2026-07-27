from flask import Flask, request, jsonify
import numpy as np
from sklearn.linear_model import LinearRegression

app = Flask(__name__)

@app.route('/health', methods=['GET'])
def health_check():
    return jsonify({"status": "healthy", "service": "Menuly ML Engine"}), 200

@app.route('/predict', methods=['POST'])
def predict():
    try:
        data = request.get_json()
        if not data:
            return jsonify({"error": "JSON body zorunludur."}), 400

        theta = data.get('theta')
        features = data.get('features')

        if theta is None or features is None:
            return jsonify({"error": "theta ve features alanları zorunludur."}), 400

        # x vektörüne bias terimi (1.0) ekle
        x = np.array([1.0] + list(features))
        theta_arr = np.array(theta)

        if len(x) != len(theta_arr):
            return jsonify({
                "error": f"Boyut uyuşmazlığı: theta boyutu ({len(theta_arr)}) ile features+bias boyutu ({len(x)}) eşit olmalıdır."
            }), 400

        prediction_minutes = np.dot(theta_arr, x)
        
        # Hazırlık süresi negatif çıkamaz
        prediction_minutes = max(0.0, prediction_minutes)

        return jsonify({
            "predicted_wait_time_minutes": round(prediction_minutes, 2)
        }), 200

    except Exception as e:
        return jsonify({"error": str(e)}), 500

@app.route('/train', methods=['POST'])
def train():
    try:
        data = request.get_json()
        if not data:
            return jsonify({"error": "JSON body zorunludur."}), 400

        training_data = data.get('training_data')

        if not training_data or len(training_data) < 2:
            return jsonify({"error": "Eğitim için en az 2 adet tamamlanmış sipariş kaydı gereklidir."}), 400

        X = []
        y = []
        for item in training_data:
            features = item.get('features')
            actual_time = item.get('actual_time')
            if features is None or actual_time is None:
                return jsonify({"error": "Eksik veri formatı. Her öğe 'features' ve 'actual_time' içermelidir."}), 400
            X.append(features)
            y.append(actual_time)

        X = np.array(X)
        y = np.array(y)

        # Linear Regression modelini kur ve eğit
        model = LinearRegression(fit_intercept=True)
        model.fit(X, y)

        # Yeni katsayıları birleştir: [intercept/bias, coef_1, coef_2, ...]
        new_theta = [float(model.intercept_)] + [float(c) for c in model.coef_]

        return jsonify({
            "theta": new_theta,
            "sample_size": len(training_data)
        }), 200

    except Exception as e:
        return jsonify({"error": f"Eğitim sırasında bir hata oluştu: {str(e)}"}), 500

if __name__ == '__main__':
    # Docker içinde çalıştığı için 0.0.0.0'a bind ediyoruz
    app.run(host='0.0.0.0', port=5000)