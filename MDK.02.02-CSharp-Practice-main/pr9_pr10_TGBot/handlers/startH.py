from create_bot import bot, scheduler, moscow_tz, creator
from aiogram import Router, F, types
from aiogram.filters import CommandStart, Command
from aiogram.types import Message, CallbackQuery
from aiogram.fsm.context import FSMContext
from keyboards.start_kb import main_kb, neiro_start, neiro_stop, task
from aiogram.fsm.context import FSMContext
import random
import json
from DB.Context import Events
import datetime

start_router = Router()

async def ExecuteTask(Message, User, Id = 0):
    await bot.send_message(text="Напоминаю\n"+Message, chat_id=User)
    if(Id != 0):
        Events.delete_by_id(Id)

@start_router.startup()
async def startup():
    bot.send_message(text="Бот начал работу", chat_id=creator)
    return
    set = await bot.get_sticker_set("Nuuhuh_by_fStikBot")
    files = []
    for x in set.stickers:
        files.append(x.file_id)
    with open("handlers/stickers_start.json","w",encoding="utf-8") as f:
        json.dump(files, f)
    events = Events.select()
    now = datetime.datetime.now(moscow_tz)
    if(len(events) != 0):
        for event in events:
            date = event.Time.replace(tzinfo=moscow_tz)
            print(date, now)
            if(date.timestamp() <= now.timestamp() and (event.RepeatDayNumber == 0 or event.RepeatDayNumber is None)):
                await ExecuteTask(event.Message, event.User, event.Id)
            elif(date.timestamp() <= now.timestamp() and event.RepeatDayNumber == now.weekday()):
                await ExecuteTask(event.Message, event.User)
            if(event.RepeatDayNumber == 0 or event.RepeatDayNumber is None):
                scheduler.add_job(ExecuteTask, 'date', run_date=date, args=[event.Message, event.User, event.Id], id=str(event.Id))
            else:
                scheduler.add_job(ExecuteTask, 'cron', day_of_week=event.RepeatDayNumber,
                    hour=date.hour, minute=date.minute, id=str(event.Id), args=[event.Message, event.User])

@start_router.message(F.text == "Таски📄")
async def TaskMenu(message: Message):
    await message.answer("Переключаю меню⚙", reply_markup=task())
    await message.delete()

@start_router.message(F.text == "Нейросеть🧠")
async def TaskMenu(message: Message):
    await message.answer("Переключаю меню⚙", reply_markup=neiro_start())
    await message.delete()

@start_router.message(CommandStart())
async def cmd_start(message: Message, state: FSMContext):
    if(state is not None):
        await state.clear()
    await message.delete()
    with open("handlers/stickers_start.json","r",encoding="utf-8") as f:
        data = json.load(f)
    await message.answer_sticker(sticker=random.choice(data),reply_markup=main_kb(message))
    print(message.from_user.id, message.chat.id)

@start_router.callback_query(F.data == "cancel")
async def Cancel(query: CallbackQuery, state: FSMContext):
    await state.set_state(None)
    await state.clear()
    await query.message.delete()