import { useState } from 'react';
import { useLocation } from 'react-router-dom';

import Button from 'react-bootstrap/Button';
import Modal from 'react-bootstrap/Modal';

import InfoDisplay from '../components/info-display';
import NewInfo from '../components/new-info';
import GamestateDisplay from '../components/gamestate-display';

export default function Solver() {
    const location = useLocation();

    const players = location.state.players;
    const gameID = location.state.gameID;

    const [info, setInfo] = useState([]);
    const [show, setShow] = useState(false);

    const [data, setData] = useState({});
    const [calculated, setCalculated] = useState(false);

    function renderInfo(info) {
        const res = [];
        info.forEach((value) => {
            res.push(<InfoDisplay id={value.id} day={value.day} summary={value.summary} onDelete={handleDelete} />);
        });
        return res;
    }

    function handleNewInfo(newInfo) {
        const temp = [...info];
        temp.push(newInfo);
        setInfo(temp);
        setShow(false);
    }

    function handleDelete(id) {
        const newInfo = [...info];
        for(let i = 0; i < newInfo.length; i++) {
            if(newInfo[i].id !== id) continue;
            newInfo.splice(i, 1);
            setInfo(newInfo);
            break;
        }
    }

    async function getGamestates() {
        try {
            const request = {
                method: 'GET',
                credentials: 'include',
                headers: {
                    "Content-Type": "application/json"
                }
            }
            const response = await fetch(`http://74.249.180.39:80/gamestates?gameId=${gameID}`, request);
            console.log(response);
            const responseData = await response.json();
            if(response.status == 200) {
                console.log("yay");
                setData(responseData);
                setCalculated(true);
            } else {
                console.log("darn");
                setCalculated(false);
            }
        } catch(err) {
            console.error(`Error getting gamestates: ${err}`);
        }
    }

    return (
        <div id="solver">
            <div id="previous-info">
                <table>
                    <thead>
                        <th>Day</th>
                        <th>Summary</th>
                        <th> </th>
                    </thead>
                    <tbody>{renderInfo(info)}</tbody>
                </table>
                <Button variant="secondary" onClick={() => setShow(true)}>+ Add New Info</Button>

                <Modal show={show} onHide={() => setShow(false)} centered scrollable animation={false} size="lg" backdrop="static">
                    <Modal.Header closeButton></Modal.Header>
                    <Modal.Body><NewInfo gameID={gameID} players={players} onSubmit={handleNewInfo} /></Modal.Body>
                </Modal>
            </div>
            <div id="conclusions">
                <Button variant="primary" onClick={getGamestates}>Calculate possible gamestates</Button>
                {calculated ? <GamestateDisplay data={data} players={players} /> : <></>}
            </div>
        </div>
    )
}