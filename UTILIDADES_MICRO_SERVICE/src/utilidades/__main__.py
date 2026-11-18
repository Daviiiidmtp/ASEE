import uvicorn

from utilidades import config

if __name__ == "__main__":
    uvicorn.run("utilidades.main:app", host=config.HOST, port=config.PORT)
