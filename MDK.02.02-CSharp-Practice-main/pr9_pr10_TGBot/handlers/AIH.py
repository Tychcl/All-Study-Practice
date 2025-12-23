from aiogram import Router, F, types
from aiogram.filters import CommandStart, Command
from aiogram.types import Message, CallbackQuery
from aiogram.fsm.context import FSMContext
from aiogram.fsm.state import State, StatesGroup
from keyboards.start_kb import main_kb, neiro_start, neiro_stop, task
import aiohttp
import time
from create_bot import bot, MistralToken
import create_bot

AI_router = Router()

class Dialog(StatesGroup):
    GigaMessages = State()
    MistralMessages = State()
    NeiroDialog = State()
    WaitRequest = State()

async def GigaAnswer(messages, max_tokens = 150):
    url = "https://gigachat.devices.sberbank.ru/api/v1/chat/completions"
    
    payload = {
        'model': 'GigaChat',
        'messages': messages,
        "stream": False,
        "repetition_penalty": 1,
        'max_tokens': max_tokens
    }
    
    headers = {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
        'Authorization': f'Bearer {create_bot.GigaToken}'
    }
    
    try:
        async with aiohttp.ClientSession() as session:
            async with session.post(url, headers=headers, json=payload, ssl=False) as response:
                if response.status == 200:
                    data = await response.json()
                    return data.get('choices', [{}])[0].get('message', {})
                else:
                    print(f"Ошибка API: {response.status}")
                    return None
    except Exception as e:
        print(f"Ошибка подключения: {e}")
        return None

async def MistralAnswer(messages, model="mistral-small-latest", temperature=0.7, max_tokens=150):
    url = "https://api.mistral.ai/v1/chat/completions"
    
    payload = {
        "model": model,
        "messages": messages,
        "temperature": temperature,
        "max_tokens": max_tokens,
        "top_p": 1,
        "stream": False,
        "safe_prompt": False,
    }
    
    headers = {
        "Content-Type": "application/json",
        "Accept": "application/json",
        "Authorization": f"Bearer {MistralToken}"
    }
    
    try:
        async with aiohttp.ClientSession() as session:
            async with session.post(
                url, 
                headers=headers, 
                json=payload,
                timeout=aiohttp.ClientTimeout(total=30)
            ) as response:
                
                # Проверяем статус ответа
                if response.status == 200:
                    data = await response.json()
                    
                    if "choices" in data and len(data["choices"]) > 0:
                        message = data["choices"][0]["message"]
                        usage_info = data.get("usage", {})
                        print(f"Использовано токенов: {usage_info.get('total_tokens', 'N/A')}")
                        return message
                    else:
                        print(f"Неожиданная структура ответа: {data}")
                        return None
                        
                elif response.status == 401:
                    print("Ошибка авторизации: неверный API ключ Mistral AI")
                    return None
                elif response.status == 429:
                    print("Превышен лимит запросов к Mistral AI")
                    return None
                elif response.status == 400:
                    error_data = await response.json()
                    print(f"Ошибка запроса Mistral AI: {error_data}")
                    return None
                else:
                    error_text = await response.text()
                    print(f"Ошибка Mistral AI API: {response.status}")
                    print(f"Тело ошибки: {error_text}")
                    return None
                    
    except aiohttp.ClientError as e:
        print(f"Сетевая ошибка при запросе к Mistral AI: {e}")
        return None
    except Exception as e:
        print(f"Неожиданная ошибка в MistralAnswer: {e}")
        return None

@AI_router.message(F.text == "Запуск⏩")
async def StartNeiro(message: Message, state: FSMContext):
    await state.clear()
    await state.update_data(GigaMessages=[])
    await message.answer("Начните общение📣", reply_markup=neiro_stop())
    await state.set_state(Dialog.WaitRequest)

@AI_router.message(F.text == "Стоп🛑")
async def StopNeiro(message: Message, state: FSMContext):
    await state.clear()
    await state.update_data(NeiroDialog=False)
    await message.answer("Всегда будем вам рады📣", reply_markup=neiro_start())

@AI_router.message(F.text == "Пусть сами болтают👀")
async def StartDialog(message: Message, state: FSMContext):
    await state.update_data(NeiroDialog=True)
    dialog = True
    giga = True
    await message.answer("Jбщение Началось📣", reply_markup=neiro_stop())
    response = {"role": "user", "content": "Начни диалог со мной"}
    #system = {'content':'Ты общаешься в мессенджере telegram, по этому делай форматирование для телеграмма', 'role':'system'}
    #await state.update_data(MistralMessages=[system])
    #await state.update_data(GigaMessages=[system])
    while(dialog):
        data = await state.get_data()
        dialog = data.get('NeiroDialog', False)
        if(not dialog):
            break
        if(giga):
            messages = data.get('GigaMessages', [])
            response = {'content':response['content'], 'role':'user'}
            messages.append(response)
            response = await GigaAnswer(messages)
            messages.append(response)
            await state.update_data(GigaMessages=messages)
        else:
            messages = data.get('MistralMessages', [])
            response = {'content':response['content'], 'role':'user'}
            messages.append(response)
            response = await MistralAnswer(messages)
            messages.append(response)
            await state.update_data(MistralMessages=messages)
        m = "GigaChat:\n" if giga else "Mistral:\n"
        giga = not giga
        if(not dialog):
            break
        await bot.send_message(text=m+response['content'], chat_id=message.chat.id)
        time.sleep(7)
        
@AI_router.message(F.text, Dialog.WaitRequest)
async def GetResponse(message: Message, state: FSMContext):
    user_message = message.text.strip()
    if not user_message:
        await message.answer("Пожалуйста, введите текст сообщения.")
        return
    user_msg = {"role": "user", "content": user_message}
    data = await state.get_data()
    messages = data.get('GigaMessages', [])
    messages.append(user_msg)
    response = await GigaAnswer(messages, 1000)#await GigaAnswer(messages)
    
    if response and response.get('content'):
        messages.append(response)
        await state.update_data(GigaMessages=messages)
        await message.answer(response['content'])
    else:
        await message.answer("Извините, произошла ошибка при обработке запроса. Попробуйте еще раз.")
        messages.pop()
        await state.update_data(GigaMessages=messages)