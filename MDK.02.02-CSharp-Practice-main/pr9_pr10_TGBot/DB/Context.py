from peewee import MySQLDatabase, Model, DateTimeField, TextField, PrimaryKeyField, BigIntegerField, SmallIntegerField, BooleanField
from decouple import config
import asyncio

db = MySQLDatabase(config('DB_NAME'), user=config('DB_USER'), password=config('DB_PASSWORD'), host=config('DB_HOST'), port=int(config('DB_PORT')))

class BaseModel(Model):
    class Meta:
        database = db
    
class Events(BaseModel):
    Id = PrimaryKeyField()
    User = BigIntegerField()
    Time = DateTimeField()
    Message = TextField()
    RepeatDayNumber = SmallIntegerField()
    RepeatSendedOnWeek = BooleanField()

class Context:
    def __init__(self):
        self.db = db

    async def Open(self):
        self.db.connect() 
    
    async def close(self):
        self.db.close() 

    async def EnsureCreate(self):
        await self.Open()
        #print(self.db.get_columns(self.db.get_tables()[0]))
        self.db.create_tables([Events])
        await self.close()

asyncio.run(Context().EnsureCreate())