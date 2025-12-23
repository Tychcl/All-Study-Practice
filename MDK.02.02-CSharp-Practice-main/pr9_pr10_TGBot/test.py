import requests
import json
import time
import base64
import os

class KandinskyAPI:
    """Класс для работы с Kandinsky API через Fusion Brain."""
    
    # Базовый URL API
    BASE_URL = 'https://api-key.fusionbrain.ai/'
    
    def __init__(self, api_key, secret_key):
        """
        :param api_key: Ваш API Key с сайта Fusion Brain
        :param secret_key: Ваш Secret Key с сайта Fusion Brain
        """
        self.api_key = api_key
        self.secret_key = secret_key
        self.auth_headers = {
            'X-Key': f'Key {self.api_key}',
            'X-Secret': f'Secret {self.secret_key}',
        }
    
    def get_model(self):
        """Получает ID доступной модели Kandinsky."""
        try:
            response = requests.get(self.BASE_URL + 'key/api/v1/models', headers=self.auth_headers)
            response.raise_for_status()
            data = response.json()
            # Предполагаем, что первая модель в списке - это Kandinsky
            return data[0]['id']
        except requests.exceptions.RequestException as e:
            print(f"Ошибка при получении модели: {e}")
            return None
    
    def generate(self, prompt, model_id, images=1, width=1024, height=1024, style="DEFAULT", negative_prompt=""):
        """
        Запускает генерацию изображения.
        
        :param prompt: Текстовый запрос (промпт)
        :param model_id: ID модели, полученное от get_model()
        :param images: Количество изображений (обычно 1)
        :param width: Ширина изображения в пикселях
        :param height: Высота изображения в пикселях
        :param style: Стиль изображения. Доступные варианты[citation:5]: 
                      "DEFAULT", "KANDINSKY", "UHD", "ANIME"
        :param negative_prompt: То, чего не должно быть на изображении
        :return: UUID задачи генерации или None в случае ошибки
        """
        params = {
            "type": "GENERATE",
            "style": style,  # Параметр стиля
            "numImages": images,
            "width": width,
            "height": height,
            "negativePromptUnclip": negative_prompt,  # Негативный промпт
            "generateParams": {
                "query": prompt
            }
        }
        
        data = {
            'model_id': (None, model_id),
            'params': (None, json.dumps(params, ensure_ascii=False), 'application/json')
        }
        
        try:
            response = requests.post(
                self.BASE_URL + 'key/api/v1/text2image/run', 
                headers=self.auth_headers, 
                files=data
            )
            response.raise_for_status()
            data = response.json()
            return data['uuid']
        except requests.exceptions.RequestException as e:
            print(f"Ошибка при запуске генерации: {e}")
            if response.status_code == 403:
                print("Проверьте корректность API ключей и наличие доступных запросов.")
            return None
        except KeyError:
            print("Неожиданный формат ответа от API.")
            return None
    
    def check_generation(self, task_id, attempts=15, delay=10):
        """
        Проверяет статус генерации и возвращает результат.
        
        :param task_id: UUID задачи, полученный от generate()
        :param attempts: Максимальное количество попыток проверки
        :param delay: Задержка между попытками в секундах
        :return: Список изображений в base64 или None
        """
        for attempt in range(attempts):
            try:
                response = requests.get(
                    self.BASE_URL + 'key/api/v1/text2image/status/' + task_id, 
                    headers=self.auth_headers
                )
                response.raise_for_status()
                data = response.json()
                
                if data['status'] == 'DONE':
                    return data['images']
                elif data['status'] == 'FAIL':
                    print(f"Генерация не удалась. Причина: {data.get('errorDescription', 'Неизвестно')}")
                    return None
                else:
                    # Генерация еще не завершена
                    print(f"Попытка {attempt + 1}/{attempts}: Генерация в процессе...")
                    time.sleep(delay)
            except requests.exceptions.RequestException as e:
                print(f"Ошибка при проверке статуса: {e}")
                time.sleep(delay)
        
        print(f"Превышено время ожидания ({attempts * delay} секунд).")
        return None
    
    def generate_and_save_image(self, prompt, save_dir="generated_images", **generate_kwargs):
        """
        Полный цикл: генерация и сохранение изображения.
        
        :param prompt: Текстовый запрос
        :param save_dir: Папка для сохранения результатов
        :param generate_kwargs: Дополнительные аргументы для метода generate()
        """
        # Создаем папку для сохранения, если её нет
        if not os.path.exists(save_dir):
            os.makedirs(save_dir)
            print(f"Создана папка '{save_dir}'")
        
        # Шаг 1: Получаем модель
        print("Получаем доступную модель...")
        model_id = self.get_model()
        if not model_id:
            return
        print(f"Модель получена: {model_id}")
        
        # Шаг 2: Запускаем генерацию
        print(f"Запускаем генерацию по запросу: '{prompt}'")
        task_id = self.generate(prompt, model_id, **generate_kwargs)
        if not task_id:
            return
        print(f"Задача создана, ID: {task_id}")
        
        # Шаг 3: Ожидаем завершения и получаем результат
        print("Ожидаем завершения генерации...")
        images_base64 = self.check_generation(task_id)
        
        # Шаг 4: Сохраняем изображение
        if images_base64:
            # API может вернуть несколько изображений, берем первое
            image_data = base64.b64decode(images_base64[0])
            
            # Создаем безопасное имя файла из промпта
            safe_prompt = "".join(c if c.isalnum() or c in (' ', '-', '_') else '_' for c in prompt[:50])
            timestamp = int(time.time())
            filename = f"{safe_prompt}_{timestamp}.jpg"
            filepath = os.path.join(save_dir, filename)
            
            with open(filepath, "wb") as f:
                f.write(image_data)
            
            print(f"Изображение успешно сохранено: {filepath}")
            return filepath
        else:
            print("Не удалось получить изображение.")

# Пример использования
def main():
    # Вставьте сюда свои ключи, полученные на Fusion Brain
    API_KEY = "YOUR_API_KEY_HERE"    # Замените на ваш ключ
    SECRET_KEY = "YOUR_SECRET_KEY_HERE"  # Замените на ваш секретный ключ
    
    # Инициализируем API
    api = KandinskyAPI(API_KEY, SECRET_KEY)
    
    api.generate_and_save_image(
        prompt="Живописный горный пейзаж, Альпы на рассвете, первые лучи солнца, кристально чистое озеро, фотореализм, высокая детализация",
        save_dir="generated_images",
        style="UHD",  # Стиль высокого качества[citation:5]
        negative_prompt="люди, здания, техника, надписи, плохое качество",  # Что исключить
        width=1152,
        height=864
    )

if __name__ == "__main__":
    main()