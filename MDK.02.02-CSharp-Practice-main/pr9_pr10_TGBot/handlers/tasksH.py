from create_bot import bot, moscow_tz, scheduler
from aiogram import Router, F, types
from aiogram.filters import Command
from aiogram.types import Message, CallbackQuery
from aiogram.fsm.state import State, StatesGroup
from aiogram.fsm.context import FSMContext
from keyboards.start_kb import inline_kb, inline_cancel
from handlers.startH import ExecuteTask
from DB.Context import Events
import datetime


task_router = Router()

class Create(StatesGroup):
    Wait = State()
    Wait_r = State()
    Original_message = State()

@task_router.message(Command("list"))
@task_router.message(F.text == "Таски📋")
async def GetTasks(message: Message):
    #print(scheduler.get_jobs())
    events = Events.select().where(Events.User == message.chat.id)
    if(len(events) == 0):
        await message.answer(text="Тасков нет 😢")
    for event in events:
        await message.answer(text=f"{event.Time}\n{event.Message}\n{event.RepeatDayNumber}", reply_markup=inline_kb(str(event.Id)))

@task_router.message(Command("add"))
@task_router.message(F.text == "Обычная➕")
async def AddTask(message: Message, state: FSMContext, delete: bool = True):
    if(delete):
        await message.delete()
    mes = await message.answer("Введите дату задачи и сообщение в таком формате\nВводить московское время\nЧЧ:ММ ДД.ММ.ГГГГ\nСообщение.", reply_markup=inline_cancel())
    await state.update_data(Original_message=mes.message_id)
    await state.set_state(Create.Wait)

@task_router.message(F.text, Create.Wait)
async def AddEvent(message: Message, state: FSMContext):
    try:
        data = message.text.split('\n')
        if(len(data) != 2):
            await message.answer("Неверный формат задачи")
            await state.clear()
            await AddTask(message, state, False)
            return
        date = datetime.datetime.strptime(data[0], '%H:%M %d.%m.%Y').replace(tzinfo=moscow_tz)
        now = datetime.datetime.now(moscow_tz)
        if(date.timestamp() <= now.timestamp()):
            await message.answer("Время уже вышло")
            print(date, now)
            await state.clear()
            await AddTask(message, state, False)
            return
        e = Events(User=message.chat.id, Time=date, Message=data[1])
        e.save()
        scheduler.add_job(ExecuteTask, 'date', run_date=date, args=[e.Message, e.User, e.Id], id=str(e.Id))
    except:
        print(Exception)
        await message.answer("Неверный формат даты или другая ошибка")
        await state.clear()
        await AddTask(message, state, False)
        return
    finally:
        state_data = await state.get_data()
        await bot.delete_message(chat_id=message.chat.id, message_id=state_data["Original_message"])
        await message.answer("Задача добавлена 👍")
        if(state is not None):
            await state.clear()

@task_router.message(Command("add_r"))
@task_router.message(F.text == "Повторка➕")
async def AddTask_r(message: Message, state: FSMContext, delete: bool = True):
    if(delete):
        await message.delete()
    mes = await message.answer("Введите Время, Номер дня недели где 1 - понедельник, а 7 - воскресенье и сообщение в таком формате\nВводить московское время\n\nЧЧ:ММ Д\nСообщение.", reply_markup=inline_cancel())
    await state.update_data(Original_message=mes.message_id)
    await state.set_state(Create.Wait_r)

@task_router.message(F.text, Create.Wait_r)
async def AddEvent_r(message: Message, state: FSMContext):
    try:
        data = message.text.split('\n')
        subdata = data[0].split(' ')
        if(len(data) != 2 | len(subdata) != 2):
            await message.answer("Неверный формат задачи")
            await state.clear()
            await AddTask_r(message, state, False)
            return
        day = int(subdata[1])
        if(day < 1 or day > 7):
            await message.answer("Неверный номер дня недели")
            await state.clear()
            await AddTask_r(message, state, False)
            return
        date = datetime.datetime.strptime(subdata[0], '%H:%M')
        print(date)
        e = Events(User=message.chat.id, Time=date, Message=data[1], RepeatDayNumber=day-1)
        e.save()
        scheduler.add_job(ExecuteTask, 'cron', day_of_week=e.RepeatDayNumber,
                    hour=date.hour, minute=date.minute, id=str(e.Id), args=[e.Message, e.User])
    except:
        print(Exception)
        await message.answer("Неверный формат даты или другая ошибка")
        await state.set_state(Create.Wait)
        await AddTask_r(message, state, False)
        return
    finally:
        state_data = await state.get_data()
        await bot.delete_message(chat_id=message.chat.id, message_id=state_data["Original_message"])
        await message.answer("Задача добавлена 👍")
        if(state is not None):
            await state.clear()

@task_router.callback_query(F.data.contains("delete"))
async def GetTasks(query: CallbackQuery):
    try:
        id = query.data.split('|')[1]
        Events.delete_by_id(id)
        if(scheduler.get_job(id) is not None):
                    scheduler.remove_job(id)
        await query.message.delete()
    except:
        await query.message.delete()
        await query.message.answer("Ошибка удаления, возможно задача уже удалена⚙")

@task_router.message(Command("delete_all"))
@task_router.message(F.text == "Удалить все☠")
async def DeleteAll(message: Message):
    try:
        events = Events.select().where(Events.User == message.chat.id)
        if(len(events) != 0):
            for event in events:
                Events.delete_by_id(event.Id)
                if(scheduler.get_job(str(event.Id)) is not None):
                    scheduler.remove_job(str(event.Id))
    except:
        await message.answer("Произошла ошибка при удалении⚙")
        return
    finally:
        await message.answer("Успешно✅")